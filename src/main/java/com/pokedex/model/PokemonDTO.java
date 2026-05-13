package com.pokedex.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Clean, structured DTO returned by our API to the frontend.
 * Hides PokéAPI internals and only exposes what we need.
 */
@Data
@Builder
public class PokemonDTO {

    private int id;
    private String name;
    private String formattedName;

    // Physical attributes
    private double heightMeters;
    private double weightKg;
    private int baseExperience;

    // Classification
    private List<String> types;
    private String genus;          // e.g. "Seed Pokémon"
    private String description;    // flavor text

    // Stats
    private List<StatDTO> stats;
    private int totalStats;

    // Abilities
    private List<AbilityDTO> abilities;

    // Sprites
    private String spriteDefault;
    private String spriteShiny;
    private String artworkDefault;
    private String artworkShiny;

    // Species info
    private int captureRate;
    private int baseHappiness;
    private boolean legendary;
    private boolean mythical;

    // Moves count
    private int moveCount;

    @Data
    @Builder
    public static class StatDTO {
        private String name;
        private String displayName;
        private int value;
    }

    @Data
    @Builder
    public static class AbilityDTO {
        private String name;
        private String displayName;
        private boolean hidden;
    }
}
