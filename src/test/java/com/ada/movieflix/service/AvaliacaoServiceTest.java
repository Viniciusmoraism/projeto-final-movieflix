package com.ada.movieflix.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ada.movieflix.dto.AvaliacaoRequestDto;
import com.ada.movieflix.dto.AvaliacaoResponseDto;
import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.entity.Usuario;
import com.ada.movieflix.exception.BusinessValidationException;
import com.ada.movieflix.exception.ResourceNotFoundException;
import com.ada.movieflix.repository.AvaliacaoRepository;
import com.ada.movieflix.repository.FilmeRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AvaliacaoServiceTest {

    @Mock
    private AvaliacaoRepository avaliacaoRepository;

    @Mock
    private FilmeRepository filmeRepository;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private AvaliacaoService avaliacaoService;

    private AvaliacaoRequestDto request;

    @BeforeEach
    void setUp() {
        request = new AvaliacaoRequestDto();
        request.setFilmeId(1L);
        request.setUsuarioId(2L);
        request.setNota(5);
        request.setDataAvaliacao(LocalDate.of(2026, 12, 15));
    }

    @Test
    void deveLancarExcecaoQuandoNotaForInvalida() {
        request.setNota(6);

        assertThrows(BusinessValidationException.class, () -> avaliacaoService.criar(request));
    }

    @Test
    void deveLancarExcecaoQuandoFilmeNaoExiste() {
        when(filmeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> avaliacaoService.criar(request));
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoExiste() {
        Filme filme = new Filme();
        filme.setId(1L);

        when(filmeRepository.findById(1L)).thenReturn(Optional.of(filme));
        when(usuarioService.buscarEntidadePorId(2L))
                .thenThrow(new ResourceNotFoundException("Usuario não encontrado para id 2"));

        assertThrows(ResourceNotFoundException.class, () -> avaliacaoService.criar(request));
    }

    @Test
    void deveCriarAvaliacaoQuandoDadosValidos() {
        Filme filme = new Filme();
        filme.setId(1L);
        filme.setTitulo("Filme X");

        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setNome("Maria");

        Avaliacao avaliacaoSalva = new Avaliacao();
        avaliacaoSalva.setId(10L);
        avaliacaoSalva.setFilme(filme);
        avaliacaoSalva.setUsuario(usuario);
        avaliacaoSalva.setNota(5);
        avaliacaoSalva.setDataAvaliacao(request.getDataAvaliacao());

        when(filmeRepository.findById(1L)).thenReturn(Optional.of(filme));
        when(usuarioService.buscarEntidadePorId(2L)).thenReturn(usuario);
        when(avaliacaoRepository.save(any(Avaliacao.class))).thenReturn(avaliacaoSalva);

        AvaliacaoResponseDto response = avaliacaoService.criar(request);

        assertEquals(10L, response.getId());
        assertEquals(1L, response.getFilmeId());
        assertEquals(2L, response.getUsuarioId());
        assertEquals(5, response.getNota());
        verify(avaliacaoRepository).save(any(Avaliacao.class));
    }
}
