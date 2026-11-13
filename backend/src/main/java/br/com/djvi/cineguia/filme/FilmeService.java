package br.com.djvi.cineguia.filme;

import br.com.djvi.cineguia.common.error.RecursoNaoEncontradoException;
import br.com.djvi.cineguia.common.error.RequisicaoInvalidaException;
import br.com.djvi.cineguia.filme.dto.FilmeDetalhe;
import br.com.djvi.cineguia.filme.dto.FilmeResumo;
import br.com.djvi.cineguia.genero.Genero;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class FilmeService {

	static final int LIMITE_PADRAO = 4;
	static final int LIMITE_MAXIMO = 12;

	private final FilmeRepository filmes;

	public FilmeService(FilmeRepository filmes) {
		this.filmes = filmes;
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

	private Filme buscar(Integer id) {
		return filmes.findComDetalhesById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Filme não encontrado."));
	}

	/** O usuário digita texto, não padrão: {@code \}, {@code %} e {@code _} valem por eles mesmos. */
	private static String escaparCuringas(String termo) {
		return termo.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}
}
