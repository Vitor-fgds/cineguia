package br.com.djvi.cineguia.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
		@NotBlank(message = "Informe o e-mail.") @Size(max = 150, message = "Use até 150 caracteres.") String email,
		@NotBlank(message = "Informe a senha.") @Size(max = 72, message = "Use até 72 caracteres.") String senha) {

	public LoginRequest {
		email = email == null ? null : email.strip();
	}
}
