

const API_BASE = '/api/v1';

// ___State___
let allPokemonNames = [];
let currentPokemon  = null;
let isShiny         = false;
let comparePokemon  = [null, null];
let isCompareMode   = false;
let activeTab       = 'stats';

// ___DOM refs ____
const searchInput    = document.getElementById('searchInput');
const searchBtn      = document.getElementById('searchBtn');
const suggestionsEl  = document.getElementById('suggestions');
const loadingState   = document.getElementById('loadingState');
const errorState     = document.getElementById('errorState');
const pokemonCard    = document.getElementById('pokemonCard');
const shinyToggle    = document.getElementById('shinyToggle');
const themeToggle    = document.getElementById('themeToggle');
const compareModeBtn = document.getElementById('compareModeBtn');
const compareSection = document.getElementById('compareSection');
const compareResults = document.getElementById('compareResults');

// Init 
document.addEventListener('DOMContentLoaded', () => {
    loadPokemonNames();
    bindEvents();
    const saved = localStorage.getItem('pokedex-theme');
    if (saved === 'light') applyTheme('light');
});

function bindEvents() {
    searchBtn.addEventListener('click', onSearch);
    searchInput.addEventListener('keydown', e => {
        if (e.key === 'Enter')     { onSearch(); }
        if (e.key === 'ArrowDown') { navigateSuggestion(1); }
        if (e.key === 'ArrowUp')   { navigateSuggestion(-1); }
        if (e.key === 'Escape')    { closeSuggestions(); }
    });
    searchInput.addEventListener('input', onInputChange);
    document.addEventListener('click', e => {
        if (!e.target.closest('.search-wrap') && !e.target.closest('.suggestions'))
            closeSuggestions();
    });

    document.querySelectorAll('.qp-btn').forEach(btn => {
        btn.addEventListener('click', () => fetchPokemon(btn.dataset.name));
    });

    shinyToggle.addEventListener('click', toggleShiny);
    themeToggle.addEventListener('click', toggleTheme);
    compareModeBtn.addEventListener('click', toggleCompareMode);

    // Tabs
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', () => switchTab(btn.dataset.tab));
    });

    // Compare buttons
    document.querySelectorAll('.compare-go').forEach(btn => {
        btn.addEventListener('click', () => {
            const slot = parseInt(btn.dataset.slot) - 1;
            const inp  = document.getElementById(`compareInput${slot + 1}`);
            const val  = inp.value.trim().toLowerCase();
            if (val) fetchCompare(val, slot);
        });
    });
    ['compareInput1','compareInput2'].forEach((id, i) => {
        document.getElementById(id).addEventListener('keydown', e => {
            if (e.key === 'Enter') {
                const val = e.target.value.trim().toLowerCase();
                if (val) fetchCompare(val, i);
            }
        });
    });
}

// Theme
function toggleTheme() {
    applyTheme(document.documentElement.classList.contains('light') ? 'dark' : 'light');
}
function applyTheme(theme) {
    if (theme === 'light') {
        document.documentElement.classList.add('light');
        themeToggle.textContent = '☀️';
        localStorage.setItem('pokedex-theme', 'light');
    } else {
        document.documentElement.classList.remove('light');
        themeToggle.textContent = '🌙';
        localStorage.setItem('pokedex-theme', 'dark');
    }
}

//Tabs
function switchTab(tab) {
    activeTab = tab;
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.toggle('active', b.dataset.tab === tab));
    document.querySelectorAll('.tab-panel').forEach(p => p.classList.toggle('active', p.id === `tab-${tab}`));
}

// Compare Mode 
function toggleCompareMode() {
    isCompareMode = !isCompareMode;
    compareModeBtn.classList.toggle('active', isCompareMode);
    if (isCompareMode) {
        compareSection.classList.add('open');
        pokemonCard.classList.add('hidden');
        loadingState.classList.add('hidden');
        errorState.classList.add('hidden');
    } else {
        compareSection.classList.remove('open');
        compareResults.classList.remove('open');
        comparePokemon = [null, null];
        document.getElementById('compareInput1').value = '';
        document.getElementById('compareInput2').value = '';
    }
}

// Compare fetch
async function fetchCompare(nameOrId, slot) {
    const btn = document.querySelectorAll('.compare-go')[slot];
    const inp = document.getElementById(`compareInput${slot + 1}`);
    const orig = btn.textContent;
    btn.textContent = '…';
    inp.disabled = true;
    try {
        const res  = await fetch(`${API_BASE}/pokemon/${encodeURIComponent(nameOrId)}`);
        if (!res.ok) { const e = await res.json().catch(()=>({})); throw new Error(e.message || `HTTP ${res.status}`); }
        comparePokemon[slot] = await res.json();
        renderCompareResults();
    } catch (err) {
        alert(`Slot ${slot + 1}: ${err.message || 'Not found.'}`);
    } finally {
        btn.textContent = orig;
        inp.disabled = false;
    }
}

function renderCompareResults() {
    if (!comparePokemon[0] && !comparePokemon[1]) { compareResults.classList.remove('open'); return; }
    compareResults.classList.add('open');

    const row = document.getElementById('compareCardsRow');
    row.innerHTML = '';

    comparePokemon.forEach((p, i) => {
        if (!p) {
            row.innerHTML += `<div class="compare-mini-card" style="display:flex;align-items:center;justify-content:center;min-height:100px;opacity:0.35;font-size:0.8rem;color:var(--text-muted)">Slot ${i+1} empty</div>`;
            return;
        }
        const pType  = (p.types?.[0] || 'normal').toLowerCase();
        const tColor = getTypeColor(pType);
        const typeBadges = (p.types||[]).map(t => `<span class="type-badge type-${t.toLowerCase()}">${t}</span>`).join('');
        const STAT_MAP = { 'hp':'stat-hp','attack':'stat-attack','defense':'stat-defense','special-attack':'stat-sp-atk','special-defense':'stat-sp-def','speed':'stat-speed' };
        const statsHtml = (p.stats||[]).map(s => {
            const pct = Math.round((s.value/255)*100);
            const cls = STAT_MAP[s.name] || 'stat-default';
            return `<div class="compare-stat-row">
                <div class="compare-stat-meta">
                    <span>${s.displayName}</span><span>${s.value}</span>
                </div>
                <div class="compare-stat-bar-bg">
                    <div class="compare-stat-bar ${cls}" style="width:0" data-target="${pct}%"></div>
                </div>
            </div>`;
        }).join('');

        row.innerHTML += `<div class="compare-mini-card">
            <div class="compare-mini-hero">
                <div class="compare-mini-hero-bg" style="background:radial-gradient(ellipse at center,${tColor} 0%,transparent 70%)"></div>
                <img class="compare-mini-img" src="${p.artworkDefault||p.spriteDefault||''}" alt="${p.name}" />
                <div class="compare-mini-number">#${String(p.id).padStart(3,'0')}</div>
                <div class="compare-mini-name">${p.formattedName||capitalize(p.name)}</div>
                <div class="compare-mini-types">${typeBadges}</div>
            </div>
            <div class="compare-stats-block">${statsHtml}</div>
        </div>`;
    });

    requestAnimationFrame(() => {
        document.querySelectorAll('.compare-stat-bar[data-target]').forEach(b => {
            setTimeout(() => { b.style.width = b.dataset.target; }, 60);
        });
        if (comparePokemon[0] && comparePokemon[1]) highlightWinners();
    });

    if (comparePokemon[0] && comparePokemon[1]) renderDiffTable();
    else document.getElementById('compareDiffBody').innerHTML = '';
}

function highlightWinners() {
    const [p1, p2] = comparePokemon;
    if (!p1 || !p2) return;
    const cards = document.querySelectorAll('.compare-mini-card');
    p1.stats.forEach((s, i) => {
        const s2 = p2.stats.find(x => x.name === s.name);
        if (!s2) return;
        const b1 = cards[0]?.querySelectorAll('.compare-stat-bar')[i];
        const b2 = cards[1]?.querySelectorAll('.compare-stat-bar')[i];
        if (b1 && b2) {
            if (s.value > s2.value)      b1.classList.add('winner');
            else if (s2.value > s.value) b2.classList.add('winner');
        }
    });
}

function renderDiffTable() {
    const [p1, p2] = comparePokemon;
    document.getElementById('diffCol1').textContent = p1.formattedName || capitalize(p1.name);
    document.getElementById('diffCol2').textContent = p2.formattedName || capitalize(p2.name);
    const tbody = document.getElementById('compareDiffBody');
    tbody.innerHTML = p1.stats.map(s => {
        const s2 = p2.stats.find(x => x.name === s.name);
        if (!s2) return '';
        const diff = s.value - s2.value;
        const p1c  = s.value > s2.value ? 'stat-win' : (s.value < s2.value ? 'stat-lose' : 'stat-tie');
        const p2c  = s2.value > s.value ? 'stat-win' : (s2.value < s.value ? 'stat-lose' : 'stat-tie');
        const dc   = diff > 0 ? 'stat-win' : (diff < 0 ? 'stat-lose' : 'stat-tie');
        return `<tr><td>${s.displayName}</td><td class="${p1c}">${s.value}</td><td class="${p2c}">${s2.value}</td><td class="${dc}">${diff===0?'—':(diff>0?'+':'')+diff}</td></tr>`;
    }).join('');

    const t1 = p1.totalStats || p1.stats.reduce((a,s)=>a+s.value,0);
    const t2 = p2.totalStats || p2.stats.reduce((a,s)=>a+s.value,0);
    const td = t1 - t2;
    tbody.innerHTML += `<tr style="border-top:2px solid var(--border);font-weight:800">
        <td style="font-family:var(--font-display);letter-spacing:0.04em">TOTAL</td>
        <td class="${t1>=t2?'stat-win':'stat-lose'}">${t1}</td>
        <td class="${t2>=t1?'stat-win':'stat-lose'}">${t2}</td>
        <td class="${td>0?'stat-win':td<0?'stat-lose':'stat-tie'}">${td>0?'+':''}${td===0?'—':td}</td>
    </tr>`;
}

//  Search 
function onSearch() {
    const val = searchInput.value.trim().toLowerCase();
    if (!val) return;
    closeSuggestions();
    fetchPokemon(val);
}

async function fetchPokemon(nameOrId) {
    if (!nameOrId) return;
    if (isCompareMode) toggleCompareMode();
    showState('loading');
    isShiny = false;
    shinyToggle.classList.remove('active');

    try {
        const res = await fetch(`${API_BASE}/pokemon/${encodeURIComponent(nameOrId)}`);
        if (!res.ok) { const e = await res.json().catch(()=>({})); throw new Error(e.message || `HTTP ${res.status}`); }
        currentPokemon = await res.json();
        renderPokemon(currentPokemon);
        showState('card');
        switchTab('stats');
        pokemonCard.scrollIntoView({ behavior: 'smooth', block: 'start' });
    } catch (err) {
        showError(err.message || 'Something went wrong.');
    }
}

//Render 
function renderPokemon(p) {
    const pType  = (p.types?.[0] || 'normal').toLowerCase();
    const tColor = getTypeColor(pType);

    document.getElementById('heroNumber').textContent = `#${String(p.id).padStart(3,'0')}`;
    document.getElementById('heroName').textContent   = p.formattedName || capitalize(p.name);
    document.getElementById('heroGenus').textContent  = p.genus || '';
    document.getElementById('heroDesc').textContent   = p.description || '';

    // Glow
    document.getElementById('heroGlow').style.background = tColor;
    document.getElementById('heroHalo').style.background = `radial-gradient(circle, ${tColor} 0%, transparent 70%)`;

    // Artwork
    const art = document.getElementById('heroArtwork');
    art.src = p.artworkDefault || p.spriteDefault || '';
    art.alt = p.formattedName || p.name;
    art.classList.remove('shiny-active');

    // Types
    document.getElementById('heroTypes').innerHTML = (p.types||[]).map(t =>
        `<span class="type-badge type-${t.toLowerCase()}">${t}</span>`
    ).join('');

    // Badges
    const badgesEl = document.getElementById('heroBadges');
    badgesEl.innerHTML = '';
    if (p.legendary) badgesEl.innerHTML += `<span class="badge badge-legendary">★ Legendary</span>`;
    if (p.mythical)  badgesEl.innerHTML += `<span class="badge badge-mythical">✦ Mythical</span>`;

    // Quick stats
    document.getElementById('qsHeight').textContent = p.heightMeters != null ? `${p.heightMeters.toFixed(1)}m` : '—';
    document.getElementById('qsWeight').textContent = p.weightKg     != null ? `${p.weightKg.toFixed(1)}kg`    : '—';
    document.getElementById('qsExp').textContent    = p.baseExperience || '—';
    document.getElementById('qsMoves').textContent  = p.moveCount     || '—';

    renderStats(p.stats || [], p.totalStats);
    renderAbilities(p.abilities || []);
    renderCatchInfo(p);
    renderSprites(p);

    shinyToggle.style.display = (p.artworkShiny || p.spriteShiny) ? '' : 'none';
}

function renderStats(stats, total) {
    document.getElementById('statTotal').textContent = total ?? stats.reduce((a,s)=>a+s.value,0);
    const MAP = { 'hp':'stat-hp','attack':'stat-attack','defense':'stat-defense','special-attack':'stat-sp-atk','special-defense':'stat-sp-def','speed':'stat-speed' };
    document.getElementById('statsList').innerHTML = stats.map(s => {
        const pct = Math.round((s.value/255)*100);
        const cls = MAP[s.name] || 'stat-default';
        return `<div class="stat-row">
            <div class="stat-meta">
                <span class="stat-name">${s.displayName}</span>
                <span class="stat-value">${s.value}</span>
            </div>
            <div class="stat-bar-bg">
                <div class="stat-bar ${cls}" style="width:0" data-target="${pct}%"></div>
            </div>
        </div>`;
    }).join('');

    requestAnimationFrame(() => {
        document.querySelectorAll('.stat-bar[data-target]').forEach(b => {
            setTimeout(() => { b.style.width = b.dataset.target; }, 60);
        });
    });
}

function renderAbilities(abilities) {
    document.getElementById('abilitiesList').innerHTML = abilities.map(a => `
        <div class="ability-item">
            <span class="ability-name">${a.displayName}</span>
            ${a.hidden ? '<span class="ability-hidden">Hidden</span>' : ''}
        </div>
    `).join('') || '<p style="color:var(--text-muted);font-size:0.85rem">No abilities data.</p>';
}

function renderCatchInfo(p) {
    document.getElementById('catchInfo').innerHTML = `
        <div class="info-item">
            <div class="info-val">${p.captureRate ?? '—'}</div>
            <div class="info-lbl">Catch Rate</div>
        </div>
        <div class="info-item">
            <div class="info-val">${p.baseHappiness ?? '—'}</div>
            <div class="info-lbl">Happiness</div>
        </div>
        <div class="info-item">
            <div class="info-val">${p.baseExperience ?? '—'}</div>
            <div class="info-lbl">Base EXP</div>
        </div>
        <div class="info-item">
            <div class="info-val">${p.moveCount ?? '—'}</div>
            <div class="info-lbl">Moves</div>
        </div>
    `;
}

function renderSprites(p) {
    const sprites = [];
    if (p.spriteDefault) sprites.push({ src: p.spriteDefault, label: 'Default' });
    if (p.spriteShiny)   sprites.push({ src: p.spriteShiny,   label: 'Shiny' });
    document.getElementById('spritesRow').innerHTML = sprites.map(s => `
        <div class="sprite-wrap">
            <img class="sprite-img" src="${s.src}" alt="${s.label}" />
            <span class="sprite-label">${s.label}</span>
        </div>
    `).join('') || '<p style="color:var(--text-muted);font-size:0.85rem">No sprites available.</p>';
}

// Shiny 
function toggleShiny() {
    if (!currentPokemon) return;
    isShiny = !isShiny;
    shinyToggle.classList.toggle('active', isShiny);
    const art = document.getElementById('heroArtwork');
    art.src = isShiny
        ? (currentPokemon.artworkShiny || currentPokemon.spriteShiny || currentPokemon.artworkDefault)
        : (currentPokemon.artworkDefault || currentPokemon.spriteDefault);
    art.classList.toggle('shiny-active', isShiny);
}

// Autocomplete 
async function loadPokemonNames() {
    try {
        const res = await fetch(`${API_BASE}/pokemon/names?limit=1010`);
        if (res.ok) allPokemonNames = await res.json();
    } catch(e) { console.warn('Names fetch failed:', e); }
}

function onInputChange() {
    const val = searchInput.value.trim().toLowerCase();
    if (!val || val.length < 2) { closeSuggestions(); return; }
    const matches = allPokemonNames
        .filter(n => n.includes(val))
        .sort((a, b) => {
            const as = a.startsWith(val), bs = b.startsWith(val);
            return (as && !bs) ? -1 : (!as && bs) ? 1 : a.localeCompare(b);
        })
        .slice(0, 8);
    showSuggestions(matches, val);
}

function showSuggestions(names, query) {
    if (!names.length) { closeSuggestions(); return; }
    suggestionsEl.innerHTML = names.map(n => {
        const hi = n.replace(new RegExp(`(${escapeRegex(query)})`, 'gi'), '<mark>$1</mark>');
        return `<div class="suggestion-item" data-name="${n}">${hi}</div>`;
    }).join('');
    suggestionsEl.classList.add('open');
    suggestionsEl.querySelectorAll('.suggestion-item').forEach(item => {
        item.addEventListener('click', () => {
            searchInput.value = item.dataset.name;
            closeSuggestions();
            fetchPokemon(item.dataset.name);
        });
    });
}

function closeSuggestions() {
    suggestionsEl.classList.remove('open');
    suggestionsEl.innerHTML = '';
}

function navigateSuggestion(dir) {
    const items  = [...suggestionsEl.querySelectorAll('.suggestion-item')];
    if (!items.length) return;
    const active = suggestionsEl.querySelector('.active');
    let idx = items.indexOf(active);
    if (active) active.classList.remove('active');
    idx = (idx + dir + items.length) % items.length;
    items[idx].classList.add('active');
    searchInput.value = items[idx].dataset.name;
}

//State
function showState(state) {
    loadingState.classList.add('hidden');
    errorState.classList.add('hidden');
    pokemonCard.classList.add('hidden');
    if (state === 'loading') loadingState.classList.remove('hidden');
    if (state === 'error')   errorState.classList.remove('hidden');
    if (state === 'card')    pokemonCard.classList.remove('hidden');
}

function showError(msg) {
    document.getElementById('errorTitle').textContent = 'Error';
    document.getElementById('errorMsg').textContent   = msg;
    showState('error');
}

// Helpers 
function capitalize(str) { return str ? str.charAt(0).toUpperCase() + str.slice(1) : ''; }
function escapeRegex(str) { return str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'); }

const TYPE_COLORS = {
    normal:'#9ea0a0', fire:'#fd7d24', water:'#4592c4', electric:'#f0c030',
    grass:'#78c850', ice:'#98d8d8', fighting:'#c03028', poison:'#a040a0',
    ground:'#e0c068', flying:'#a890f0', psychic:'#f85888', bug:'#a8b820',
    rock:'#b8a038', ghost:'#705898', dragon:'#7038f8', dark:'#705848',
    steel:'#b8b8d0', fairy:'#ee99ac'
};
function getTypeColor(type) { return TYPE_COLORS[type] || '#888'; }
