package br.com.djvi.cineguia.genero;

import br.com.djvi.cineguia.genero.dto.GeneroResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/generos")
public class GeneroController {

	private final GeneroService service;

	public GeneroController(GeneroService service) {
		this.service = service;
	}

	@GetMapping
	public List<GeneroResponse> listar() {
		return service.listar();
	}

	@GetMapping("/{id}")
	public GeneroResponse buscar(@PathVariable Integer id) {
		return service.buscar(id);
	}
}
