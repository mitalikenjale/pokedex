package com.pokedex.service;

import com.pokedex.model.PokeApiResponse;
import com.pokedex.model.PokeApiSpeciesResponse;
import com.pokedex.model.PokemonDTO;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Maps raw PokéAPI responses to clean PokemonDTO.
 * Centralises all transformation logic for easy extensibility.
 */
@Component
public class PokemonMapper {

    private static final Map<String, String> STAT_DISPLAY_NAMES = Map.of(
            "hp", "HP",
            "attack", "Attack",
            "defense", "Defense",
            "special-attack", "Sp. Atk",
            "special-defense", "Sp. Def",
            "speed", "Speed"
    );

    public PokemonDTO map(PokeApiResponse raw, PokeApiSpeciesResponse species) {
        List<PokemonDTO.StatDTO> stats = buildStats(raw);
        int totalStats = stats.stream().mapToInt(PokemonDTO.StatDTO::getValue).sum();

        PokemonDTO.PokemonDTOBuilder builder = PokemonDTO.builder()
                .id(raw.getId())
                .name(raw.getName())
                .formattedName(capitalize(raw.getName()))
                .heightMeters(raw.getHeight() / 10.0)
                .weightKg(raw.getWeight() / 10.0)
                .baseExperience(raw.getBaseExperience())
                .types(extractTypes(raw))
                .stats(stats)
                .totalStats(totalStats)
                .abilities(extractAbilities(raw))
                .spriteDefault(raw.getSprites() != null ? raw.getSprites().getFrontDefault() : null)
                .spriteShiny(raw.getSprites() != null ? raw.getSprites().getFrontShiny() : null)
                .artworkDefault(extractArtwork(raw))
                .artworkShiny(extractArtworkShiny(raw))
                .moveCount(raw.getMoves() != null ? raw.getMoves().size() : 0);

        if (species != null) {
            builder.genus(extractGenus(species))
                   .description(extractDescription(species))
                   .captureRate(species.getCaptureRate())
                   .baseHappiness(species.getBaseHappiness())
                   .legendary(species.isLegendary())
                   .mythical(species.isMythical());
        }

        return builder.build();
    }

    private List<String> extractTypes(PokeApiResponse raw) {
        if (raw.getTypes() == null) return List.of();
        return raw.getTypes().stream()
                .sorted((a, b) -> Integer.compare(a.getSlot(), b.getSlot()))
                .map(t -> capitalize(t.getType().getName()))
                .collect(Collectors.toList());
    }

    private List<PokemonDTO.StatDTO> buildStats(PokeApiResponse raw) {
        if (raw.getStats() == null) return List.of();
        return raw.getStats().stream()
                .map(s -> PokemonDTO.StatDTO.builder()
                        .name(s.getStat().getName())
                        .displayName(STAT_DISPLAY_NAMES.getOrDefault(
                                s.getStat().getName(), capitalize(s.getStat().getName())))
                        .value(s.getBaseStat())
                        .build())
                .collect(Collectors.toList());
    }

    private List<PokemonDTO.AbilityDTO> extractAbilities(PokeApiResponse raw) {
        if (raw.getAbilities() == null) return List.of();
        return raw.getAbilities().stream()
                .sorted((a, b) -> Integer.compare(a.getSlot(), b.getSlot()))
                .map(a -> PokemonDTO.AbilityDTO.builder()
                        .name(a.getAbility().getName())
                        .displayName(formatAbilityName(a.getAbility().getName()))
                        .hidden(a.isHidden())
                        .build())
                .collect(Collectors.toList());
    }

    private String extractGenus(PokeApiSpeciesResponse species) {
        if (species.getGenera() == null) return null;
        return species.getGenera().stream()
                .filter(g -> "en".equals(g.getLanguage().getName()))
                .map(PokeApiSpeciesResponse.Genus::getGenus)
                .findFirst()
                .orElse(null);
    }

    private String extractDescription(PokeApiSpeciesResponse species) {
        if (species.getFlavorTextEntries() == null) return null;
        return species.getFlavorTextEntries().stream()
                .filter(e -> "en".equals(e.getLanguage().getName()))
                .map(PokeApiSpeciesResponse.FlavorTextEntry::getFlavorText)
                .filter(Objects::nonNull)
                .map(t -> t.replaceAll("[\\n\\f\\r]", " ").replaceAll("\\s+", " ").trim())
                .findFirst()
                .orElse(null);
    }

    private String extractArtwork(PokeApiResponse raw) {
        try {
            return raw.getSprites().getOther().getOfficialArtwork().getFrontDefault();
        } catch (NullPointerException e) {
            return raw.getSprites() != null ? raw.getSprites().getFrontDefault() : null;
        }
    }

    private String extractArtworkShiny(PokeApiResponse raw) {
        try {
            return raw.getSprites().getOther().getOfficialArtwork().getFrontShiny();
        } catch (NullPointerException e) {
            return raw.getSprites() != null ? raw.getSprites().getFrontShiny() : null;
        }
    }

    private String capitalize(String input) {
        if (input == null || input.isEmpty()) return input;
        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }

    private String formatAbilityName(String name) {
        if (name == null) return null;
        return java.util.Arrays.stream(name.split("-"))
                .map(this::capitalize)
                .collect(Collectors.joining(" "));
    }
}
