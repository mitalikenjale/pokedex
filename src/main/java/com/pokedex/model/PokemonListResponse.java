package com.pokedex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PokemonListResponse {

    private int count;
    private String next;
    private String previous;
    private List<NamedResource> results;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class NamedResource {
        private String name;
        private String url;

        @JsonProperty("id")
        private Integer id;
    }
}
