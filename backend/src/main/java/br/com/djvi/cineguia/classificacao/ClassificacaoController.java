package br.com.djvi.cineguia.classificacao;

import br.com.djvi.cineguia.classificacao.dto.ClassificacaoResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/classificacoes")
public class ClassificacaoController {

	private final ClassificacaoService service;

	public ClassificacaoController(ClassificacaoService service) {
		this.service = service;
	}

	@GetMapping
	public List<ClassificacaoResponse> listar() {
		return service.listar();
	}
}
