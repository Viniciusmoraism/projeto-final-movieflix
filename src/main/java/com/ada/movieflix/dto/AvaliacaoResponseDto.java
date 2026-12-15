package com.ada.movieflix.dto;

import java.time.LocalDate;

public class AvaliacaoResponseDto {

    private Long id;
    private Long filmeId;
    private String tituloFilme;
    private Long usuarioId;
    private String nomeUsuario;
    private Integer nota;
    private LocalDate dataAvaliacao;

    public AvaliacaoResponseDto() {
    }

    public AvaliacaoResponseDto(
            Long id,
            Long filmeId,
            String tituloFilme,
            Long usuarioId,
            String nomeUsuario,
            Integer nota,
            LocalDate dataAvaliacao
    ) {
        this.id = id;
        this.filmeId = filmeId;
        this.tituloFilme = tituloFilme;
        this.usuarioId = usuarioId;
        this.nomeUsuario = nomeUsuario;
        this.nota = nota;
        this.dataAvaliacao = dataAvaliacao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFilmeId() {
        return filmeId;
    }

    public void setFilmeId(Long filmeId) {
        this.filmeId = filmeId;
    }

    public String getTituloFilme() {
        return tituloFilme;
    }

    public void setTituloFilme(String tituloFilme) {
        this.tituloFilme = tituloFilme;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public Integer getNota() {
        return nota;
    }

    public void setNota(Integer nota) {
        this.nota = nota;
    }

    public LocalDate getDataAvaliacao() {
        return dataAvaliacao;
    }

    public void setDataAvaliacao(LocalDate dataAvaliacao) {
        this.dataAvaliacao = dataAvaliacao;
    }
}
