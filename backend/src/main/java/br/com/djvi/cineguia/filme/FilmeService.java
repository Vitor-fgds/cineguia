package br.com.djvi.cineguia.filme;

import br.com.djvi.cineguia.avaliacao.AvaliacaoRepository;
import br.com.djvi.cineguia.classificacao.Classificacao;
import br.com.djvi.cineguia.classificacao.ClassificacaoRepository;
import br.com.djvi.cineguia.common.dto.Pagina;
import br.com.djvi.cineguia.common.error.ConflitoException;
import br.com.djvi.cineguia.common.error.RecursoNaoEncontradoException;
import br.com.djvi.cineguia.common.error.RequisicaoInvalidaException;
import br.com.djvi.cineguia.filme.dto.FilmeDetalhe;
import br.com.djvi.cineguia.filme.dto.FilmeFormulario;
import br.com.djvi.cineguia.filme.dto.FilmeRequest;
import br.com.djvi.cineguia.filme.dto.FilmeResumo;
import br.com.djvi.cineguia.genero.Genero;
import br.com.djvi.cineguia.genero.GeneroRepository;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class FilmeService {

	static final int LIMITE_PADRAO = 4;
	static final int LIMITE_MAXIMO = 12;

	private static final String CAMPOS_INVALIDOS = "Há campos inválidos. Corrija e tente de novo.";

	private final FilmeRepository filmes;
	private final GeneroRepository generos;
	private final ClassificacaoRepository classificacoes;
	private final AvaliacaoRepository avaliacoes;

	public FilmeService(FilmeRepository filmes, GeneroRepository generos,
			ClassificacaoRepository classificacoes, AvaliacaoRepository avaliacoes) {
		this.filmes = filmes;
		this.generos = generos;
		this.classificacoes = classificacoes;
		this.avaliacoes = avaliacoes;
	}

	/** RF05, RF06, RF09: filtros combinados, ordem fixa (com desempate) e página. */
	public Pagina<FilmeResumo> listar(String q, Integer genero, Integer classificacao, String ordem,
			Pageable pageable) {
		var pagina = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), ordenacao(ordem));
		return Pagina.from(filmes.findAll(FilmeSpecs.catalogo(q, genero, classificacao), pagina), FilmeResumo::from);
	}

	private static Sort ordenacao(String ordem) {
		var porTitulo = Sort.Order.asc("titulo").ignoreCase();
		var porId = Sort.Order.asc("id");
		return switch (ordem == null || ordem.isBlank() ? "titulo" : ordem.strip()) {
			case "titulo" -> Sort.by(porTitulo, porId);
			case "ano" -> Sort.by(Sort.Order.desc("anoLancamento"), porTitulo, porId);
			case "nota" -> Sort.by(Sort.Order.desc("nota").nullsLast(), porTitulo, porId);
			default -> throw new RequisicaoInvalidaException("O parâmetro 'ordem' é inválido.");
		};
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
	public FilmeFormulario formulario(Integer id, Integer adminId) {
		return FilmeFormulario.from(buscar(id), avaliacoes.notaDe(id, adminId).orElse(null));
	}

	/** RF13. Valida RN05 e as referências (RN02) antes de gravar. */
	@Transactional
	public FilmeFormulario criar(FilmeRequest req, Integer adminId) {
		exigirTituloLivre(req, 0);
		var classificacao = classificacaoDe(req);
		var filme = new Filme(req.titulo(), req.sinopse(), req.imagemUrl(), req.linkStreaming(), anoDe(req),
				classificacao);
		return preencherEGravar(filme, req, classificacao, adminId);
	}

	/** RF15. O próprio filme não conta como duplicado. */
	@Transactional
	public FilmeFormulario atualizar(Integer id, FilmeRequest req, Integer adminId) {
		var filme = buscar(id);
		exigirTituloLivre(req, id);
		var classificacao = classificacaoDe(req);
		return preencherEGravar(filme, req, classificacao, adminId);
	}

	/** RF16. A confirmação (RN07) é do cliente. */
	@Transactional
	public void excluir(Integer id) {
		filmes.delete(buscar(id));
		filmes.flush();
	}

	/** RF20: nota informada vira (ou troca) a avaliação deste administrador; vazia retira a dele. */
	private FilmeFormulario formularioAvaliado(Filme filme, BigDecimal nota, Integer adminId) {
		if (nota == null) {
			avaliacoes.remover(filme.getId(), adminId);
		} else {
			avaliacoes.gravar(filme.getId(), adminId, nota);
		}
		return formulario(filme.getId(), adminId);
	}

	/** Copia o pedido para o filme (os gêneros são conferidos aqui), grava e aplica a nota do administrador. */
	private FilmeFormulario preencherEGravar(Filme filme, FilmeRequest req, Classificacao classificacao,
			Integer adminId) {
		var generosDoFilme = generosDe(req);
		filme.atualizar(req.titulo(), req.sinopse(), req.imagemUrl(), req.linkStreaming(), req.plataforma(),
				anoDe(req), duracaoDe(req), classificacao, generosDoFilme);
		return formularioAvaliado(gravar(filme), req.nota(), adminId);
	}

	private Filme gravar(Filme filme) {
		try {
			return filmes.saveAndFlush(filme);
		} catch (DataIntegrityViolationException e) {
			// Corrida: outro pedido gravou o mesmo título+ano entre a checagem e o INSERT/UPDATE.
			var erro = tituloRepetido(filme.getAnoLancamento());
			erro.initCause(e);
			throw erro;
		}
	}

	private void exigirTituloLivre(FilmeRequest req, Integer ignorarId) {
		if (filmes.existeTituloAno(req.titulo(), anoDe(req), ignorarId)) {
			throw tituloRepetido(anoDe(req));
		}
	}

	private static ConflitoException tituloRepetido(short ano) {
		var mensagem = "Já existe um filme com este título e o ano %d no catálogo.".formatted(ano);
		return new ConflitoException(mensagem, Map.of("titulo", mensagem));
	}

	private Classificacao classificacaoDe(FilmeRequest req) {
		return classificacoes.findById(req.classificacaoId())
				.orElseThrow(() -> new RequisicaoInvalidaException(CAMPOS_INVALIDOS,
						Map.of("classificacaoId", "Classificação não encontrada.")));
	}

	private Set<Genero> generosDe(FilmeRequest req) {
		var encontrados = generos.findAllById(req.generoIds());
		if (encontrados.size() != req.generoIds().size()) {
			throw new RequisicaoInvalidaException(CAMPOS_INVALIDOS,
					Map.of("generoIds", "Gênero não encontrado."));
		}
		return new LinkedHashSet<>(encontrados);
	}

	private static short anoDe(FilmeRequest req) {
		return req.anoLancamento().shortValue();
	}

	private static Short duracaoDe(FilmeRequest req) {
		return req.duracaoMin() == null ? null : req.duracaoMin().shortValue();
	}

	private Filme buscar(Integer id) {
		return filmes.findComDetalhesById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Filme não encontrado."));
	}
}
