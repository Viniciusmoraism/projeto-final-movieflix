package com.ada.movieflix.service;

import com.ada.movieflix.dto.FilmeRequestDto;
import com.ada.movieflix.dto.FilmeResponseDto;
import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.exception.ResourceNotFoundException;
import com.ada.movieflix.repository.FilmeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FilmeService {

    private final FilmeRepository filmeRepository;

    public FilmeService(FilmeRepository filmeRepository) {
        this.filmeRepository = filmeRepository;
    }

    @Transactional
    public FilmeResponseDto criar(FilmeRequestDto request) {
        Filme filme = new Filme();
        filme.setTitulo(request.getTitulo());
        filme.setGenero(request.getGenero());
        filme.setAno(request.getAno());

        Filme salvo = filmeRepository.save(filme);
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<FilmeResponseDto> listar() {
        return filmeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmeResponseDto buscarPorId(Long id) {
        Filme filme = filmeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filme não encontrado para id " + id));
        return toResponse(filme);
    }

    @Transactional(readOnly = true)
    public Filme buscarEntidadePorId(Long id) {
        return filmeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filme não encontrado para id " + id));
    }

    private FilmeResponseDto toResponse(Filme filme) {
        return new FilmeResponseDto(
                filme.getId(),
                filme.getTitulo(),
                filme.getGenero(),
                filme.getAno()
        );
    }
}
