package com.ada.movieflix.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.ada.movieflix.dto.FilmeResponseDto;
import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.exception.ResourceNotFoundException;
import com.ada.movieflix.repository.FilmeRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FilmeServiceTest {

    @Mock
    private FilmeRepository filmeRepository;

    @InjectMocks
    private FilmeService filmeService;

    @Test
    void deveBuscarFilmePorIdQuandoExistir() {
        Filme filme = new Filme();
        filme.setId(1L);
        filme.setTitulo("Filme A");
        filme.setGenero("Drama");
        filme.setAno(2020);

        when(filmeRepository.findById(1L)).thenReturn(Optional.of(filme));

        FilmeResponseDto response = filmeService.buscarPorId(1L);

        assertEquals(1L, response.getId());
        assertEquals("Filme A", response.getTitulo());
    }

    @Test
    void deveLancarExcecaoQuandoFilmeNaoExistir() {
        when(filmeRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> filmeService.buscarPorId(2L));
    }
}
