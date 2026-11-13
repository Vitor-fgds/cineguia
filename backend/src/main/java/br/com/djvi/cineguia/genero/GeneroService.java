package br.com.djvi.cineguia.genero;

import br.com.djvi.cineguia.common.error.RecursoNaoEncontradoException;
import br.com.djvi.cineguia.genero.dto.GeneroResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GeneroService {

	private final GeneroRepository generos;

	public GeneroService(GeneroRepository generos) {
		this.generos = generos;
	}

	public List<GeneroResponse> listar() {
		return generos.listarComQtdFilmes();
	}

	public GeneroResponse buscar(Integer id) {
		return generos.buscarComQtdFilmes(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Gênero não encontrado."));
	}
}
