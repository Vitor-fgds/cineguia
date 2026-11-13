package br.com.djvi.cineguia.filme.dto;

import br.com.djvi.cineguia.filme.Filme;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Dados do cartão do catálogo (RF01). {@code nota} é a média dos administradores (RF20), nula sem avaliações.
 * {@code duracaoMin} e {@code linkStreaming} (já públicos no detalhe) alimentam a lista do administrador (RF14).
 */
public record FilmeResumo(
		Integer id,
		String titulo,
		Short anoLancamento,
		String imagemUrl,
		Referencia classificacao,
		List<Referencia> generos,
		BigDecimal nota,
		Short duracaoMin,
		String linkStreaming) {

	public static FilmeResumo from(Filme filme) {
		return new FilmeResumo(filme.getId(), filme.getTitulo(), filme.getAnoLancamento(),
				filme.getImagemUrl(), classificacaoDe(filme), generosDe(filme), filme.getNota(),
				filme.getDuracaoMin(), filme.getLinkStreaming());
	}

	public static Referencia classificacaoDe(Filme filme) {
		return new Referencia(filme.getClassificacao().getId(), filme.getClassificacao().getNome());
	}

	public static List<Referencia> generosDe(Filme filme) {
		return filme.getGeneros().stream()
				.map(g -> new Referencia(g.getId(), g.getNome()))
				.sorted(Comparator.comparing(Referencia::nome, String.CASE_INSENSITIVE_ORDER))
				.toList();
	}
}
