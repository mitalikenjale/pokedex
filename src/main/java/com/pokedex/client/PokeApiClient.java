package com.pokedex.client;

import com.pokedex.exception.PokeApiException;
import com.pokedex.exception.PokemonNotFoundException;
import com.pokedex.model.PokeApiResponse;
import com.pokedex.model.PokeApiSpeciesResponse;
import com.pokedex.model.PokemonListResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class PokeApiClient {

    private final RestTemplate restTemplate;

    @Value("${pokeapi.base-url:https://pokeapi.co/api/v2}")
    private String baseUrl;

    /**
     * Fetch raw Pokémon data by name or ID.
     */
    public PokeApiResponse fetchPokemon(String nameOrId) {
        String url = baseUrl + "/pokemon/" + nameOrId.toLowerCase().trim();
        log.info("Calling PokéAPI: {}", url);
        try {
            return restTemplate.getForObject(url, PokeApiResponse.class);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new PokemonNotFoundException(nameOrId);
            }
            throw new PokeApiException("PokéAPI returned error: " + ex.getStatusCode(), ex);
        } catch (ResourceAccessException ex) {
            throw new PokeApiException("Could not reach PokéAPI (timeout or network issue)", ex);
        } catch (Exception ex) {
            throw new PokeApiException("Unexpected error calling PokéAPI", ex);
        }
    }

    /**
     * Fetch species data (flavor text, genus, legendary status, etc.)
     */
    public PokeApiSpeciesResponse fetchSpecies(int pokemonId) {
        String url = baseUrl + "/pokemon-species/" + pokemonId;
        log.info("Calling PokéAPI species: {}", url);
        try {
            return restTemplate.getForObject(url, PokeApiSpeciesResponse.class);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.warn("Species not found for id {}", pokemonId);
                return null; // species might not exist for all pokemon
            }
            throw new PokeApiException("PokéAPI species error: " + ex.getStatusCode(), ex);
        } catch (ResourceAccessException ex) {
            throw new PokeApiException("Could not reach PokéAPI species endpoint", ex);
        }
    }

    /**
     * Fetch paginated list of all Pokémon names (for autocomplete).
     */
    public PokemonListResponse fetchAllPokemon(int limit, int offset) {
        String url = baseUrl + "/pokemon?limit=" + limit + "&offset=" + offset;
        log.info("Fetching pokemon list: {}", url);
        try {
            return restTemplate.getForObject(url, PokemonListResponse.class);
        } catch (HttpClientErrorException | ResourceAccessException ex) {
            throw new PokeApiException("Failed to fetch Pokémon list", ex);
        }
    }
}
