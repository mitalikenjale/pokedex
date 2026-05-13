package com.pokedex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PokeApiSpeciesResponse {

    @JsonProperty("flavor_text_entries")
    private List<FlavorTextEntry> flavorTextEntries;

    @JsonProperty("genera")
    private List<Genus> genera;

    @JsonProperty("capture_rate")
    private int captureRate;

    @JsonProperty("base_happiness")
    private int baseHappiness;

    @JsonProperty("is_legendary")
    private boolean legendary;

    @JsonProperty("is_mythical")
    private boolean mythical;

    @JsonProperty("evolution_chain")
    private EvolutionChainRef evolutionChain;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FlavorTextEntry {
        @JsonProperty("flavor_text")
        private String flavorText;
        private Language language;
        private Version version;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Language {
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Version {
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Genus {
        private String genus;
        private Language language;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EvolutionChainRef {
        private String url;
    }
}
