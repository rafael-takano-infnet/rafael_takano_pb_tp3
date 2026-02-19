package br.com.locadora.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class FilmeRequestDTO {

    @NotBlank(message = "Título é obrigatório")
    @Size(max = 255, message = "Título deve ter no máximo 255 caracteres")
    private String titulo;

    @NotBlank(message = "Diretor é obrigatório")
    @Size(max = 255, message = "Diretor deve ter no máximo 255 caracteres")
    private String diretor;

    @NotNull(message = "Ano é obrigatório")
    @Min(value = 1888, message = "Ano deve ser no mínimo 1888")
    private Integer ano;

    @NotBlank(message = "Gênero é obrigatório")
    @Size(max = 100, message = "Gênero deve ter no máximo 100 caracteres")
    private String genero;

    @NotNull(message = "Disponibilidade é obrigatória")
    private Boolean disponivel = true;

    public FilmeRequestDTO() {
    }

    public FilmeRequestDTO(String titulo, String diretor, Integer ano, String genero, Boolean disponivel) {
        this.titulo = titulo;
        this.diretor = diretor;
        this.ano = ano;
        this.genero = genero;
        this.disponivel = disponivel;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDiretor() {
        return diretor;
    }

    public void setDiretor(String diretor) {
        this.diretor = diretor;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public Boolean getDisponivel() {
        return disponivel;
    }

    public void setDisponivel(Boolean disponivel) {
        this.disponivel = disponivel;
    }
}
