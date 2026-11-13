package br.com.djvi.cineguia.genero;

import br.com.djvi.cineguia.common.error.ConflitoException;
import br.com.djvi.cineguia.common.error.EmUsoException;
import br.com.djvi.cineguia.common.error.RecursoNaoEncontradoException;
import br.com.djvi.cineguia.genero.dto.GeneroRequest;
import br.com.djvi.cineguia.genero.dto.GeneroResponse;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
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

	/** RF17. Nome único sem diferenciar maiúsculas e acentos. */
	@Transactional
	public GeneroResponse criar(GeneroRequest req) {
		exigirNomeLivre(req.nome(), 0);
		var genero = gravar(new Genero(req.nome()));
		return new GeneroResponse(genero.getId(), genero.getNome(), 0);
	}

	/** Renomear para o mesmo nome com outra caixa é permitido (o próprio gênero não conta). */
	@Transactional
	public GeneroResponse atualizar(Integer id, GeneroRequest req) {
		var genero = existente(id);
		exigirNomeLivre(req.nome(), id);
		genero.setNome(req.nome());
		gravar(genero);
		return new GeneroResponse(id, genero.getNome(), generos.contarFilmes(id));
	}

	/** RN06: gênero com filmes vinculados não sai. */
	@Transactional
	public void excluir(Integer id) {
		var genero = existente(id);
		long qtd = generos.contarFilmes(id);
		if (qtd > 0) {
			throw new EmUsoException("O gênero %s tem %d %s.".formatted(genero.getNome(), qtd,
					qtd == 1 ? "filme vinculado" : "filmes vinculados"), qtd);
		}
		generos.delete(genero);
		generos.flush();
	}

	private Genero existente(Integer id) {
		return generos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Gênero não encontrado."));
	}

	private void exigirNomeLivre(String nome, Integer ignorarId) {
		if (generos.existeNome(nome, ignorarId)) {
			throw nomeRepetido(null);
		}
	}

	private Genero gravar(Genero genero) {
		try {
			return generos.saveAndFlush(genero);
		} catch (DataIntegrityViolationException e) {
			throw nomeRepetido(e); // corrida no índice uq_genero_nome
		}
	}

	private static ConflitoException nomeRepetido(Throwable causa) {
		var mensagem = "Já existe um gênero com esse nome.";
		var erro = new ConflitoException(mensagem, Map.of("nome", mensagem));
		if (causa != null) {
			erro.initCause(causa);
		}
		return erro;
	}
}
