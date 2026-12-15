package com.ada.movieflix.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class AvaliacaoRequestDto {

    @NotNull(message = "filmeId é obrigatório")
    private Long filmeId;

    @NotNull(message = "usuarioId é obrigatório")
    private Long usuarioId;

    @NotNull(message = "nota é obrigatória")
    @Min(value = 1, message = "nota deve ser maior ou igual a 1")
    @Max(value = 5, message = "nota deve ser menor ou igual a 5")
    private Integer nota;

    @NotNull(message = "dataAvaliacao é obrigatória")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataAvaliacao;

    public Long getFilmeId() {
        return filmeId;
    }

    public void setFilmeId(Long filmeId) {
        this.filmeId = filmeId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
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
