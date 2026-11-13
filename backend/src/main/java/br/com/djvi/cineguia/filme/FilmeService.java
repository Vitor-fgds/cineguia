package br.com.djvi.cineguia.filme;

import br.com.djvi.cineguia.classificacao.Classificacao;
import br.com.djvi.cineguia.classificacao.ClassificacaoRepository;
import br.com.djvi.cineguia.common.error.ConflitoException;
import br.com.djvi.cineguia.common.error.RecursoNaoEncontradoException;
import br.com.djvi.cineguia.common.error.RequisicaoInvalidaException;
import br.com.djvi.cineguia.filme.dto.FilmeDetalhe;
import br.com.djvi.cineguia.filme.dto.FilmeFormulario;
import br.com.djvi.cineguia.filme.dto.FilmeRequest;
import br.com.djvi.cineguia.filme.dto.FilmeResumo;
import br.com.djvi.cineguia.genero.Genero;
import br.com.djvi.cineguia.genero.GeneroRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class FilmeService {

	static final int LIMITE_PADRAO = 4;
	static final int LIMITE_MAXIMO = 12;

	private final FilmeRepository filmes;
	private final GeneroRepository generos;
	private final ClassificacaoRepository classificacoes;

	public FilmeService(FilmeRepository filmes, GeneroRepository generos,
			ClassificacaoRepository classificacoes) {
		this.filmes = filmes;
		this.generos = generos;
		this.classificacoes = classificacoes;
	}

	/** Um filtro por vez (a Fase 6 combina). Busca em branco equivale a nenhum filtro. */
	public List<FilmeResumo> listar(String q, Integer genero, Integer classificacao) {
		var termo = q == null ? "" : q.strip();
		int filtros = (termo.isEmpty() ? 0 : 1) + (genero != null ? 1 : 0) + (classificacao != null ? 1 : 0);
		if (filtros > 1) {
			throw new RequisicaoInvalidaException("Use apenas um filtro por vez: busca, gênero ou classificação.");
		}
		List<Filme> encontrados;
		if (!termo.isEmpty()) {
			encontrados = filmes.buscarPorTitulo("%" + escaparCuringas(termo) + "%");
		} else if (genero != null) {
			encontrados = filmes.listarPorGenero(genero);
		} else if (classificacao != null) {
			encontrados = filmes.listarPorClassificacao(classificacao);
		} else {
			encontrados = filmes.listarTodos();
		}
		return encontrados.stream().map(FilmeResumo::from).toList();
	}

	public FilmeDetalhe detalhar(Integer id) {
		return FilmeDetalhe.from(buscar(id));
	}

	public List<FilmeResumo> relacionados(Integer id, Integer limite) {
		var filme = buscar(id);
		Set<Integer> generoIds = filme.getGeneros().stream().map(Genero::getId).collect(Collectors.toSet());
		if (generoIds.isEmpty()) {
			return List.of();
		}
		int tamanho = limite == null ? LIMITE_PADRAO : Math.clamp(limite, 1, LIMITE_MAXIMO);
		return filmes.relacionados(id, generoIds, Limit.of(tamanho)).stream().map(FilmeResumo::from).toList();
	}

	/** Dados do formulário de edição (RF15). */
	public FilmeFormulario formulario(Integer id) {
		return FilmeFormulario.from(buscar(id));
	}

	/** RF13. Valida RN05 e as referências (RN02) antes de gravar. */
	@Transactional
	public FilmeFormulario criar(FilmeRequest req) {
		short ano = req.anoLancamento().shortValue();
		exigirTituloLivre(req.titulo(), ano, 0);
		var classificacao = classificacaoDe(req);
		var generosDoFilme = generosDe(req);

		var filme = new Filme(req.titulo(), req.sinopse(), req.imagemUrl(), req.linkStreaming(), ano,
				classificacao);
		filme.atualizar(req.titulo(), req.sinopse(), req.imagemUrl(), req.linkStreaming(), req.plataforma(),
				ano, duracaoDe(req), classificacao, generosDoFilme);
		return FilmeFormulario.from(gravar(filme, req.titulo(), ano));
	}

	/** RF15. O próprio filme não conta como duplicado. */
	@Transactional
	public FilmeFormulario atualizar(Integer id, FilmeRequest req) {
		var filme = buscar(id);
		short ano = req.anoLancamento().shortValue();
		exigirTituloLivre(req.titulo(), ano, id);
		var classificacao = classificacaoDe(req);
		var generosDoFilme = generosDe(req);

		filme.atualizar(req.titulo(), req.sinopse(), req.imagemUrl(), req.linkStreaming(), req.plataforma(),
				ano, duracaoDe(req), classificacao, generosDoFilme);
		return FilmeFormulario.from(gravar(filme, req.titulo(), ano));
	}

	/** RF16. A confirmação (RN07) é do cliente. */
	@Transactional
	public void excluir(Integer id) {
		filmes.delete(buscar(id));
		filmes.flush();
	}

	private Filme gravar(Filme filme, String titulo, short ano) {
		try {
			return filmes.saveAndFlush(filme);
		} catch (DataIntegrityViolationException e) {
			// Corrida: outro pedido gravou o mesmo título+ano entre a checagem e o INSERT/UPDATE.
			throw tituloRepetido(titulo, ano, e);
		}
	}

	private void exigirTituloLivre(String titulo, short ano, Integer ignorarId) {
		if (filmes.existeTituloAno(titulo, ano, ignorarId)) {
			throw tituloRepetido(titulo, ano, null);
		}
	}

	private static ConflitoException tituloRepetido(String titulo, short ano, Throwable causa) {
		var mensagem = "Já existe um filme com este título e o ano %d no catálogo.".formatted(ano);
		var erro = new ConflitoException(mensagem, Map.of("titulo", mensagem));
		if (causa != null) {
			erro.initCause(causa);
		}
		return erro;
	}

	private Classificacao classificacaoDe(FilmeRequest req) {
		return classificacoes.findById(req.classificacaoId())
				.orElseThrow(() -> new RequisicaoInvalidaException("Há campos inválidos. Corrija e tente de novo.",
						Map.of("classificacaoId", "Classificação não encontrada.")));
	}

	private Set<Genero> generosDe(FilmeRequest req) {
		var encontrados = generos.findAllById(req.generoIds());
		if (encontrados.size() != req.generoIds().size()) {
			throw new RequisicaoInvalidaException("Há campos inválidos. Corrija e tente de novo.",
					Map.of("generoIds", "Gênero não encontrado."));
		}
		return new LinkedHashSet<>(encontrados);
	}

	private static Short duracaoDe(FilmeRequest req) {
		return req.duracaoMin() == null ? null : req.duracaoMin().shortValue();
	}

	private Filme buscar(Integer id) {
		return filmes.findComDetalhesById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Filme não encontrado."));
	}

	/** O usuário digita texto, não padrão: {@code \}, {@code %} e {@code _} valem por eles mesmos. */
	private static String escaparCuringas(String termo) {
		return termo.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}
}
