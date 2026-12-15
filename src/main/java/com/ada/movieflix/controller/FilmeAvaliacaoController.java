package com.ada.movieflix.controller;

import com.ada.movieflix.dto.AvaliacaoResponseDto;
import com.ada.movieflix.service.AvaliacaoService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/filmes")
public class FilmeAvaliacaoController {

    private final AvaliacaoService avaliacaoService;

    public FilmeAvaliacaoController(AvaliacaoService avaliacaoService) {
        this.avaliacaoService = avaliacaoService;
    }

    @GetMapping("/{id}/avaliacoes")
    public ResponseEntity<List<AvaliacaoResponseDto>> listarAvaliacoesDoFilme(@PathVariable("id") Long filmeId) {
        return ResponseEntity.ok(avaliacaoService.listarPorFilme(filmeId));
    }
}
