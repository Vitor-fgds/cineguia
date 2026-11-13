package br.com.djvi.cineguia.classificacao.dto;

/** Classificação com a quantidade de filmes vinculados (RF04). */
public record ClassificacaoResponse(Integer id, String nome, String descricao, long qtdFilmes) {
}
