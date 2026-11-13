package br.com.djvi.cineguia.genero.dto;

/** Gênero com a quantidade de filmes vinculados (RF03). */
public record GeneroResponse(Integer id, String nome, long qtdFilmes) {
}
