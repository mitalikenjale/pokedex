package com.pokedex.controller;

import com.pokedex.model.PokemonDTO;
import com.pokedex.service.PokemonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/pokemon")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PokemonController {

    private final PokemonService pokemonService;

    /**
     * GET /api/v1/pokemon/{nameOrId}
     * Fetch a Pokémon by name (e.g. "pikachu") or numeric ID (e.g. "25").
     */
    @GetMapping("/{nameOrId}")
    public ResponseEntity<PokemonDTO> getPokemon(@PathVariable String nameOrId) {
        log.info("GET /api/v1/pokemon/{}", nameOrId);
        PokemonDTO pokemon = pokemonService.getPokemon(nameOrId);
        return ResponseEntity.ok(pokemon);
    }

    /**
     * GET /api/v1/pokemon/names?limit=1000&offset=0
     * Returns a list of Pokémon names for autocomplete/search suggestions.
     */
    @GetMapping("/names")
    public ResponseEntity<List<String>> getPokemonNames(
            @RequestParam(defaultValue = "1000") int limit,
            @RequestParam(defaultValue = "0") int offset) {

        if (limit < 1 || limit > 10000) {
            throw new IllegalArgumentException("Limit must be between 1 and 10000");
        }
        if (offset < 0) {
            throw new IllegalArgumentException("Offset must be non-negative");
        }

        log.info("GET /api/v1/pokemon/names?limit={}&offset={}", limit, offset);
        List<String> names = pokemonService.getPokemonNames(limit, offset);
        return ResponseEntity.ok(names);
    }

    /**
     * GET /api/v1/pokemon/health
     * Simple health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "Pokédex API"));
    }
}
