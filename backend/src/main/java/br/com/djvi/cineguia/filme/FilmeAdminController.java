package br.com.djvi.cineguia.filme;

import br.com.djvi.cineguia.filme.dto.FilmeFormulario;
import br.com.djvi.cineguia.filme.dto.FilmeRequest;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Manutenção de filmes pelo administrador (RF13, RF15, RF16). A lista do admin (RF14) é {@code GET /api/filmes}. */
@RestController
@RequestMapping("/api/admin/filmes")
public class FilmeAdminController {

	private final FilmeService service;

	public FilmeAdminController(FilmeService service) {
		this.service = service;
	}

	@GetMapping("/{id}")
	public FilmeFormulario formulario(@PathVariable Integer id, @AuthenticationPrincipal Jwt jwt) {
		return service.formulario(id, adminId(jwt));
	}

	@PostMapping
	public ResponseEntity<FilmeFormulario> criar(@Valid @RequestBody FilmeRequest req,
			@AuthenticationPrincipal Jwt jwt) {
		var criado = service.criar(req, adminId(jwt));
		return ResponseEntity.created(URI.create("/api/admin/filmes/" + criado.id())).body(criado);
	}

	@PutMapping("/{id}")
	public FilmeFormulario atualizar(@PathVariable Integer id, @Valid @RequestBody FilmeRequest req,
			@AuthenticationPrincipal Jwt jwt) {
		return service.atualizar(id, req, adminId(jwt));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Integer id) {
		service.excluir(id);
		return ResponseEntity.noContent().build();
	}

	private static Integer adminId(Jwt jwt) {
		return Integer.valueOf(jwt.getSubject());
	}
}
