package com.pokedex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * Raw response model from PokéAPI /pokemon/{name}
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PokeApiResponse {

    private int id;
    private String name;
    private int height;
    private int weight;

    @JsonProperty("base_experience")
    private int baseExperience;

    private Sprites sprites;
    private List<TypeSlot> types;
    private List<StatSlot> stats;
    private List<AbilitySlot> abilities;
    private List<MoveSlot> moves;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Sprites {
        @JsonProperty("front_default")
        private String frontDefault;

        @JsonProperty("front_shiny")
        private String frontShiny;

        @JsonProperty("back_default")
        private String backDefault;

        private Other other;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Other {
            @JsonProperty("official-artwork")
            private OfficialArtwork officialArtwork;

            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class OfficialArtwork {
                @JsonProperty("front_default")
                private String frontDefault;

                @JsonProperty("front_shiny")
                private String frontShiny;
            }
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TypeSlot {
        private int slot;
        private NamedResource type;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StatSlot {
        @JsonProperty("base_stat")
        private int baseStat;
        private int effort;
        private NamedResource stat;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AbilitySlot {
        @JsonProperty("is_hidden")
        private boolean hidden;
        private int slot;
        private NamedResource ability;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MoveSlot {
        private NamedResource move;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class NamedResource {
        private String name;
        private String url;
    }
}
