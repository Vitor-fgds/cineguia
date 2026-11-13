package br.com.djvi.cineguia.filme.dto;

import br.com.djvi.cineguia.filme.Filme;
import java.util.Comparator;
import java.util.List;

/** Dados do cartão do catálogo (RF01). */
public record FilmeResumo(
		Integer id,
		String titulo,
		Short anoLancamento,
		String imagemUrl,
		Referencia classificacao,
		List<Referencia> generos) {

	public static FilmeResumo from(Filme filme) {
		return new FilmeResumo(filme.getId(), filme.getTitulo(), filme.getAnoLancamento(),
				filme.getImagemUrl(), classificacaoDe(filme), generosDe(filme));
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
