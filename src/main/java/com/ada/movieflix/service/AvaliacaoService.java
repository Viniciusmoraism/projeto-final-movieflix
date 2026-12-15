package com.ada.movieflix.service;

import com.ada.movieflix.dto.AvaliacaoRequestDto;
import com.ada.movieflix.dto.AvaliacaoResponseDto;
import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.entity.Usuario;
import com.ada.movieflix.exception.BusinessValidationException;
import com.ada.movieflix.exception.ResourceNotFoundException;
import com.ada.movieflix.repository.AvaliacaoRepository;
import com.ada.movieflix.repository.FilmeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final FilmeRepository filmeRepository;
    private final UsuarioService usuarioService;

    public AvaliacaoService(
            AvaliacaoRepository avaliacaoRepository,
            FilmeRepository filmeRepository,
            UsuarioService usuarioService
    ) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.filmeRepository = filmeRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public AvaliacaoResponseDto criar(AvaliacaoRequestDto request) {
        if (request.getNota() < 1 || request.getNota() > 5) {
            throw new BusinessValidationException("nota deve estar entre 1 e 5");
        }

        Filme filme = filmeRepository.findById(request.getFilmeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Filme não encontrado para id " + request.getFilmeId()));

        Usuario usuario = usuarioService.buscarEntidadePorId(request.getUsuarioId());

        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setFilme(filme);
        avaliacao.setUsuario(usuario);
        avaliacao.setNota(request.getNota());
        avaliacao.setDataAvaliacao(request.getDataAvaliacao());

        Avaliacao salva = avaliacaoRepository.save(avaliacao);
        return toResponse(salva);
    }

    @Transactional(readOnly = true)
    public List<AvaliacaoResponseDto> listar() {
        return avaliacaoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AvaliacaoResponseDto> listarPorFilme(Long filmeId) {
        boolean filmeExiste = filmeRepository.existsById(filmeId);
        if (!filmeExiste) {
            throw new ResourceNotFoundException("Filme não encontrado para id " + filmeId);
        }

        return avaliacaoRepository.findByFilmeId(filmeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AvaliacaoResponseDto toResponse(Avaliacao avaliacao) {
        return new AvaliacaoResponseDto(
                avaliacao.getId(),
                avaliacao.getFilme().getId(),
                avaliacao.getFilme().getTitulo(),
                avaliacao.getUsuario().getId(),
                avaliacao.getUsuario().getNome(),
                avaliacao.getNota(),
                avaliacao.getDataAvaliacao()
        );
    }
}
