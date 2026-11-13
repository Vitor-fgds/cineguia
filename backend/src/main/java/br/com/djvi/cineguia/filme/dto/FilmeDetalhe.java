package br.com.djvi.cineguia.filme.dto;

import br.com.djvi.cineguia.filme.Filme;
import java.math.BigDecimal;
import java.util.List;

/** Página do filme (RF07, RF08, RF20). */
public record FilmeDetalhe(
		Integer id,
		String titulo,
		Short anoLancamento,
		String imagemUrl,
		Referencia classificacao,
		List<Referencia> generos,
		String sinopse,
		Short duracaoMin,
		String linkStreaming,
		String plataforma,
		BigDecimal nota) {

	public static FilmeDetalhe from(Filme filme) {
		return new FilmeDetalhe(filme.getId(), filme.getTitulo(), filme.getAnoLancamento(),
				filme.getImagemUrl(), FilmeResumo.classificacaoDe(filme), FilmeResumo.generosDe(filme),
				filme.getSinopse(), filme.getDuracaoMin(), filme.getLinkStreaming(), filme.getPlataforma(), filme.getNota());
	}
}
