package br.com.djvi.cineguia.filme;

import br.com.djvi.cineguia.common.dto.Pagina;
import br.com.djvi.cineguia.filme.dto.FilmeDetalhe;
import br.com.djvi.cineguia.filme.dto.FilmeResumo;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Catálogo público (RF01–RF09). */
@RestController
@RequestMapping("/api/filmes")
public class FilmeController {

	private final FilmeService service;

	public FilmeController(FilmeService service) {
		this.service = service;
	}

	@GetMapping
	public Pagina<FilmeResumo> listar(@RequestParam(required = false) String q,
			@RequestParam(required = false) Integer genero,
			@RequestParam(required = false) Integer classificacao,
			@RequestParam(required = false) String ordem,
			@ParameterObject Pageable pageable) {
		return service.listar(q, genero, classificacao, ordem, pageable);
	}

	@GetMapping("/{id}")
	public FilmeDetalhe detalhar(@PathVariable Integer id) {
		return service.detalhar(id);
	}

	@GetMapping("/{id}/relacionados")
	public List<FilmeResumo> relacionados(@PathVariable Integer id,
			@RequestParam(required = false) Integer limite) {
		return service.relacionados(id, limite);
	}
}
