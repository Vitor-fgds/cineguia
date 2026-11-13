package br.com.djvi.cineguia.genero.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Criar ou renomear gênero (RF17). */
public record GeneroRequest(
		@NotBlank(message = "Digite o nome do gênero.")
		@Size(max = 60, message = "O nome pode ter no máximo 60 caracteres.")
		String nome) {

	public GeneroRequest {
		nome = nome == null ? null : nome.strip();
	}
}
