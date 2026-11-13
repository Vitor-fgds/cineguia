package br.com.djvi.cineguia.admin;

import br.com.djvi.cineguia.admin.dto.PainelResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Painel do administrador (RF12). */
@RestController
@RequestMapping("/api/admin/painel")
public class PainelController {

	private final PainelService service;

	public PainelController(PainelService service) {
		this.service = service;
	}

	@GetMapping
	public PainelResponse painel() {
		return service.montar();
	}
}
