package br.com.djvi.cineguia.genero;

import br.com.djvi.cineguia.genero.dto.GeneroRequest;
import br.com.djvi.cineguia.genero.dto.GeneroResponse;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Manutenção de gêneros pelo administrador (RF17). A lista é {@code GET /api/generos}. */
@RestController
@RequestMapping("/api/admin/generos")
public class GeneroAdminController {

	private final GeneroService service;

	public GeneroAdminController(GeneroService service) {
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<GeneroResponse> criar(@Valid @RequestBody GeneroRequest req) {
		var criado = service.criar(req);
		return ResponseEntity.created(URI.create("/api/generos/" + criado.id())).body(criado);
	}

	@PutMapping("/{id}")
	public GeneroResponse atualizar(@PathVariable Integer id, @Valid @RequestBody GeneroRequest req) {
		return service.atualizar(id, req);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Integer id) {
		service.excluir(id);
		return ResponseEntity.noContent().build();
	}
}
