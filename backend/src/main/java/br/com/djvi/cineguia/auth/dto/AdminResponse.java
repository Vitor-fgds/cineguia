package br.com.djvi.cineguia.auth.dto;

import br.com.djvi.cineguia.admin.Administrador;

public record AdminResponse(Integer id, String nome, String email) {

	public static AdminResponse from(Administrador admin) {
		return new AdminResponse(admin.getId(), admin.getNome(), admin.getEmail());
	}
}
