package br.com.djvi.cineguia.classificacao;

import br.com.djvi.cineguia.classificacao.dto.ClassificacaoRequest;
import br.com.djvi.cineguia.classificacao.dto.ClassificacaoResponse;
import br.com.djvi.cineguia.common.error.ConflitoException;
import br.com.djvi.cineguia.common.error.EmUsoException;
import br.com.djvi.cineguia.common.error.RecursoNaoEncontradoException;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ClassificacaoService {

	private final ClassificacaoRepository classificacoes;

	public ClassificacaoService(ClassificacaoRepository classificacoes) {
		this.classificacoes = classificacoes;
	}

	public List<ClassificacaoResponse> listar() {
		return classificacoes.listarComQtdFilmes();
	}

	/** RF18. Nome único sem diferenciar maiúsculas e acentos. */
	@Transactional
	public ClassificacaoResponse criar(ClassificacaoRequest req) {
		exigirNomeLivre(req.nome(), 0);
		var c = gravar(new Classificacao(req.nome(), req.descricao()));
		return new ClassificacaoResponse(c.getId(), c.getNome(), c.getDescricao(), 0);
	}

	@Transactional
	public ClassificacaoResponse atualizar(Integer id, ClassificacaoRequest req) {
		var c = existente(id);
		exigirNomeLivre(req.nome(), id);
		c.setNome(req.nome());
		c.setDescricao(req.descricao());
		gravar(c);
		return new ClassificacaoResponse(id, c.getNome(), c.getDescricao(), classificacoes.contarFilmes(id));
	}

	/** RN06: classificação com filmes vinculados não sai. */
	@Transactional
	public void excluir(Integer id) {
		var c = existente(id);
		long qtd = classificacoes.contarFilmes(id);
		if (qtd > 0) {
			throw new EmUsoException("A classificação %s tem %d %s.".formatted(c.getNome(), qtd,
					qtd == 1 ? "filme vinculado" : "filmes vinculados"), qtd);
		}
		classificacoes.delete(c);
		classificacoes.flush();
	}

	private Classificacao existente(Integer id) {
		return classificacoes.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Classificação não encontrada."));
	}

	private void exigirNomeLivre(String nome, Integer ignorarId) {
		if (classificacoes.existeNome(nome, ignorarId)) {
			throw nomeRepetido(null);
		}
	}

	private Classificacao gravar(Classificacao c) {
		try {
			return classificacoes.saveAndFlush(c);
		} catch (DataIntegrityViolationException e) {
			throw nomeRepetido(e); // corrida no índice uq_classificacao_nome
		}
	}

	private static ConflitoException nomeRepetido(Throwable causa) {
		var mensagem = "Já existe uma classificação com esse nome.";
		var erro = new ConflitoException(mensagem, Map.of("nome", mensagem));
		if (causa != null) {
			erro.initCause(causa);
		}
		return erro;
	}
}
