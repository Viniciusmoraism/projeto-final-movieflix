package com.ada.movieflix.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UsuarioRequestDto {

    @NotBlank(message = "nome é obrigatório")
    private String nome;

    @NotNull(message = "idade é obrigatória")
    @Min(value = 0, message = "idade deve ser maior ou igual a 0")
    @Max(value = 130, message = "idade deve ser menor ou igual a 130")
    private Integer idade;

    @NotBlank(message = "pais é obrigatório")
    private String pais;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }
}
