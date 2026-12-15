package com.ada.movieflix.controller;

import com.ada.movieflix.dto.AvaliacaoRequestDto;
import com.ada.movieflix.dto.AvaliacaoResponseDto;
import com.ada.movieflix.service.AvaliacaoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/avaliacoes")
public class AvaliacaoController {

    private final AvaliacaoService avaliacaoService;

    public AvaliacaoController(AvaliacaoService avaliacaoService) {
        this.avaliacaoService = avaliacaoService;
    }

    @PostMapping
    public ResponseEntity<AvaliacaoResponseDto> criar(@Valid @RequestBody AvaliacaoRequestDto request) {
        AvaliacaoResponseDto response = avaliacaoService.criar(request);
        return ResponseEntity
                .created(URI.create("/avaliacoes/" + response.getId()))
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<AvaliacaoResponseDto>> listar() {
        return ResponseEntity.ok(avaliacaoService.listar());
    }
}
