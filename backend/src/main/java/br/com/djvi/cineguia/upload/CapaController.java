package br.com.djvi.cineguia.upload;

import java.net.URI;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Envio de capa pelo administrador (RF19). */
@RestController
@RequestMapping("/api/admin/capas")
public class CapaController {

	private final CapaService service;

	public CapaController(CapaService service) {
		this.service = service;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<CapaResponse> enviar(@RequestParam("arquivo") MultipartFile arquivo) {
		var capa = service.salvar(arquivo);
		return ResponseEntity.created(URI.create(capa.url())).body(capa);
	}
}
