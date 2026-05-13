package com.pokedex.service;

import com.pokedex.client.PokeApiClient;
import com.pokedex.exception.PokemonNotFoundException;
import com.pokedex.model.PokeApiResponse;
import com.pokedex.model.PokeApiSpeciesResponse;
import com.pokedex.model.PokemonDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PokemonServiceTest {

    @Mock PokeApiClient pokeApiClient;
    @Mock PokemonMapper pokemonMapper;

    @InjectMocks PokemonService pokemonService;

    private PokeApiResponse mockRaw;
    private PokeApiSpeciesResponse mockSpecies;
    private PokemonDTO mockDto;

    @BeforeEach
    void setUp() {
        mockRaw     = new PokeApiResponse();
        mockRaw.setId(25);
        mockRaw.setName("pikachu");

        mockSpecies = new PokeApiSpeciesResponse();

        mockDto = PokemonDTO.builder()
                .id(25).name("pikachu").formattedName("Pikachu")
                .types(List.of("Electric"))
                .build();
    }

    @Test
    void getPokemon_validName_returnsMappedDTO() {
        when(pokeApiClient.fetchPokemon("pikachu")).thenReturn(mockRaw);
        when(pokeApiClient.fetchSpecies(25)).thenReturn(mockSpecies);
        when(pokemonMapper.map(mockRaw, mockSpecies)).thenReturn(mockDto);

        PokemonDTO result = pokemonService.getPokemon("pikachu");

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("pikachu");
        verify(pokeApiClient, times(1)).fetchPokemon("pikachu");
    }

    @Test
    void getPokemon_numericId_fetchesByNumber() {
        when(pokeApiClient.fetchPokemon("25")).thenReturn(mockRaw);
        when(pokeApiClient.fetchSpecies(25)).thenReturn(mockSpecies);
        when(pokemonMapper.map(mockRaw, mockSpecies)).thenReturn(mockDto);

        PokemonDTO result = pokemonService.getPokemon("25");
        assertThat(result).isNotNull();
    }

    @Test
    void getPokemon_hyphenatedName_allowed() {
        PokeApiResponse mrMimeRaw = new PokeApiResponse();
        mrMimeRaw.setId(122); mrMimeRaw.setName("mr-mime");
        when(pokeApiClient.fetchPokemon("mr-mime")).thenReturn(mrMimeRaw);
        when(pokeApiClient.fetchSpecies(122)).thenReturn(mockSpecies);
        when(pokemonMapper.map(mrMimeRaw, mockSpecies)).thenReturn(mockDto);

        assertThatNoException().isThrownBy(() -> pokemonService.getPokemon("mr-mime"));
    }

    @Test
    void getPokemon_blankName_throwsIllegalArgument() {
        assertThatThrownBy(() -> pokemonService.getPokemon("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be blank");
    }

    @Test
    void getPokemon_specialChars_throwsIllegalArgument() {
        assertThatThrownBy(() -> pokemonService.getPokemon("pikachu!"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getPokemon_tooLong_throwsIllegalArgument() {
        String longName = "a".repeat(101);
        assertThatThrownBy(() -> pokemonService.getPokemon(longName))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("too long");
    }

    @Test
    void getPokemon_notFound_propagatesException() {
        when(pokeApiClient.fetchPokemon("missingno99"))
                .thenThrow(new PokemonNotFoundException("missingno99"));
        assertThatThrownBy(() -> pokemonService.getPokemon("missingno99"))
                .isInstanceOf(PokemonNotFoundException.class);
    }
}
