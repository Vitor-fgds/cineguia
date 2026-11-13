package br.com.djvi.cineguia.classificacao;

import br.com.djvi.cineguia.classificacao.dto.ClassificacaoRequest;
import br.com.djvi.cineguia.classificacao.dto.ClassificacaoResponse;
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

/** Manutenção de classificações pelo administrador (RF18). A lista é {@code GET /api/classificacoes}. */
@RestController
@RequestMapping("/api/admin/classificacoes")
public class ClassificacaoAdminController {

	private final ClassificacaoService service;

	public ClassificacaoAdminController(ClassificacaoService service) {
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<ClassificacaoResponse> criar(@Valid @RequestBody ClassificacaoRequest req) {
		var criada = service.criar(req);
		return ResponseEntity.created(URI.create("/api/classificacoes")).body(criada);
	}

	@PutMapping("/{id}")
	public ClassificacaoResponse atualizar(@PathVariable Integer id, @Valid @RequestBody ClassificacaoRequest req) {
		return service.atualizar(id, req);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Integer id) {
		service.excluir(id);
		return ResponseEntity.noContent().build();
	}
}
