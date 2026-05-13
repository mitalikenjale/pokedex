package com.pokedex.service;

import com.pokedex.model.PokeApiResponse;
import com.pokedex.model.PokeApiSpeciesResponse;
import com.pokedex.model.PokemonDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class PokemonMapperTest {

    private PokemonMapper mapper;

    @BeforeEach
    void setUp() { mapper = new PokemonMapper(); }

    private PokeApiResponse buildRaw() {
        PokeApiResponse raw = new PokeApiResponse();
        raw.setId(1); raw.setName("bulbasaur");
        raw.setHeight(7); raw.setWeight(69);
        raw.setBaseExperience(64);

        PokeApiResponse.TypeSlot typeSlot = new PokeApiResponse.TypeSlot();
        typeSlot.setSlot(1);
        PokeApiResponse.NamedResource typeRes = new PokeApiResponse.NamedResource();
        typeRes.setName("grass"); typeSlot.setType(typeRes);
        raw.setTypes(List.of(typeSlot));

        PokeApiResponse.StatSlot statSlot = new PokeApiResponse.StatSlot();
        statSlot.setBaseStat(45);
        PokeApiResponse.NamedResource statRes = new PokeApiResponse.NamedResource();
        statRes.setName("hp"); statSlot.setStat(statRes);
        raw.setStats(List.of(statSlot));

        PokeApiResponse.AbilitySlot abilitySlot = new PokeApiResponse.AbilitySlot();
        abilitySlot.setHidden(false); abilitySlot.setSlot(1);
        PokeApiResponse.NamedResource abilRes = new PokeApiResponse.NamedResource();
        abilRes.setName("overgrow"); abilitySlot.setAbility(abilRes);
        raw.setAbilities(List.of(abilitySlot));

        raw.setMoves(List.of(new PokeApiResponse.MoveSlot(), new PokeApiResponse.MoveSlot()));

        PokeApiResponse.Sprites sprites = new PokeApiResponse.Sprites();
        sprites.setFrontDefault("https://example.com/bulbasaur.png");
        raw.setSprites(sprites);

        return raw;
    }

    @Test
    void map_basicFields_correct() {
        PokemonDTO dto = mapper.map(buildRaw(), null);
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getName()).isEqualTo("bulbasaur");
        assertThat(dto.getFormattedName()).isEqualTo("Bulbasaur");
        assertThat(dto.getHeightMeters()).isEqualTo(0.7);
        assertThat(dto.getWeightKg()).isEqualTo(6.9);
        assertThat(dto.getBaseExperience()).isEqualTo(64);
    }

    @Test
    void map_types_extracted() {
        PokemonDTO dto = mapper.map(buildRaw(), null);
        assertThat(dto.getTypes()).containsExactly("Grass");
    }

    @Test
    void map_stats_hasDisplayName() {
        PokemonDTO dto = mapper.map(buildRaw(), null);
        assertThat(dto.getStats()).hasSize(1);
        assertThat(dto.getStats().get(0).getDisplayName()).isEqualTo("HP");
        assertThat(dto.getStats().get(0).getValue()).isEqualTo(45);
    }

    @Test
    void map_totalStats_summed() {
        PokemonDTO dto = mapper.map(buildRaw(), null);
        assertThat(dto.getTotalStats()).isEqualTo(45);
    }

    @Test
    void map_abilities_formatted() {
        PokemonDTO dto = mapper.map(buildRaw(), null);
        assertThat(dto.getAbilities().get(0).getDisplayName()).isEqualTo("Overgrow");
        assertThat(dto.getAbilities().get(0).isHidden()).isFalse();
    }

    @Test
    void map_nullSpecies_noException() {
        assertThatNoException().isThrownBy(() -> mapper.map(buildRaw(), null));
    }

    @Test
    void map_withSpecies_descriptionCleaned() {
        PokeApiSpeciesResponse species = new PokeApiSpeciesResponse();
        PokeApiSpeciesResponse.FlavorTextEntry entry = new PokeApiSpeciesResponse.FlavorTextEntry();
        entry.setFlavorText("A strange\nseed was\nplanted.");
        PokeApiSpeciesResponse.Language lang = new PokeApiSpeciesResponse.Language();
        lang.setName("en");
        entry.setLanguage(lang);
        species.setFlavorTextEntries(List.of(entry));

        PokemonDTO dto = mapper.map(buildRaw(), species);
        assertThat(dto.getDescription()).doesNotContain("\n").contains("A strange seed was planted.");
    }

    @Test
    void map_moveCount_correct() {
        PokemonDTO dto = mapper.map(buildRaw(), null);
        assertThat(dto.getMoveCount()).isEqualTo(2);
    }
}
