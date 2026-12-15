package com.ada.movieflix.controller;

import com.ada.movieflix.dto.FilmeRequestDto;
import com.ada.movieflix.dto.FilmeResponseDto;
import com.ada.movieflix.service.FilmeService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/filmes")
public class FilmeController {

    private final FilmeService filmeService;

    public FilmeController(FilmeService filmeService) {
        this.filmeService = filmeService;
    }

    @PostMapping
    public ResponseEntity<FilmeResponseDto> criar(@Valid @RequestBody FilmeRequestDto request) {
        FilmeResponseDto response = filmeService.criar(request);
        return ResponseEntity
                .created(URI.create("/filmes/" + response.getId()))
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<FilmeResponseDto>> listar() {
        return ResponseEntity.ok(filmeService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FilmeResponseDto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(filmeService.buscarPorId(id));
    }
}
