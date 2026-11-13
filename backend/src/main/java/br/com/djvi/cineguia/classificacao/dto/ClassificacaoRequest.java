package br.com.djvi.cineguia.classificacao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Criar ou editar classificação (RF18). */
public record ClassificacaoRequest(
		@NotBlank(message = "Digite o nome da classificação.")
		@Size(max = 40, message = "O nome pode ter no máximo 40 caracteres.")
		String nome,

		@Size(max = 120, message = "A descrição pode ter no máximo 120 caracteres.")
		String descricao) {

	public ClassificacaoRequest {
		nome = nome == null ? null : nome.strip();
		descricao = descricao == null || descricao.isBlank() ? null : descricao.strip();
	}
}
