package com.pokedex.service;

import com.pokedex.client.PokeApiClient;
import com.pokedex.model.PokeApiResponse;
import com.pokedex.model.PokeApiSpeciesResponse;
import com.pokedex.model.PokemonDTO;
import com.pokedex.model.PokemonListResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PokemonService {

    private final PokeApiClient pokeApiClient;
    private final PokemonMapper pokemonMapper;

    /**
     * Fetch a Pokémon by name or numeric ID.
     * Results are cached in the "pokemon" cache with TTL + max-size eviction.
     */
    @Cacheable(value = "pokemon", key = "#nameOrId.toLowerCase().trim()")
    public PokemonDTO getPokemon(String nameOrId) {
        validateInput(nameOrId);
        log.info("Cache miss — fetching from PokéAPI for: {}", nameOrId);

        PokeApiResponse raw = pokeApiClient.fetchPokemon(nameOrId);
        PokeApiSpeciesResponse species = pokeApiClient.fetchSpecies(raw.getId());

        return pokemonMapper.map(raw, species);
    }

    /**
     * Fetch the full list of Pokémon names for autocomplete.
     * Cached since this rarely changes (10,000 limit covers all generations).
     */
    @Cacheable(value = "pokemonList", key = "'all-' + #limit + '-' + #offset")
    public List<String> getPokemonNames(int limit, int offset) {
        log.info("Cache miss — fetching pokemon list: limit={}, offset={}", limit, offset);
        PokemonListResponse response = pokeApiClient.fetchAllPokemon(limit, offset);
        if (response == null || response.getResults() == null) {
            return List.of();
        }
        return response.getResults().stream()
                .map(PokemonListResponse.NamedResource::getName)
                .collect(Collectors.toList());
    }

    private void validateInput(String nameOrId) {
        if (!StringUtils.hasText(nameOrId)) {
            throw new IllegalArgumentException("Pokémon name or ID must not be blank");
        }
        String cleaned = nameOrId.trim();
        if (cleaned.length() > 100) {
            throw new IllegalArgumentException("Pokémon name is too long");
        }
        // Must be alphanumeric with optional hyphens (pokemon like "mr-mime") or a number
        if (!cleaned.matches("^[a-zA-Z0-9][a-zA-Z0-9\\-]*$")) {
            throw new IllegalArgumentException(
                    "Invalid Pokémon name. Use letters, numbers, and hyphens only.");
        }
    }
}
