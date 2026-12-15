package com.ada.movieflix.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class FilmeRequestDto {

    @NotBlank(message = "titulo é obrigatório")
    private String titulo;

    @NotBlank(message = "genero é obrigatório")
    private String genero;

    @NotNull(message = "ano é obrigatório")
    @Min(value = 1888, message = "ano deve ser maior ou igual a 1888")
    @Max(value = 3000, message = "ano deve ser menor ou igual a 3000")
    private Integer ano;

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }
}
