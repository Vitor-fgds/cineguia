package br.com.djvi.cineguia.filme.dto;

import br.com.djvi.cineguia.filme.Filme;
import br.com.djvi.cineguia.genero.Genero;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

/** Dados do filme como o formulário de edição os usa (RF15). {@code minhaNota} é a do administrador logado. */
public record FilmeFormulario(
		Integer id,
		String titulo,
		Short anoLancamento,
		Short duracaoMin,
		String sinopse,
		String imagemUrl,
		String linkStreaming,
		String plataforma,
		Integer classificacaoId,
		List<Integer> generoIds,
		OffsetDateTime criadoEm,
		OffsetDateTime atualizadoEm,
		BigDecimal minhaNota) {

	public static FilmeFormulario from(Filme filme, BigDecimal minhaNota) {
		var generoIds = filme.getGeneros().stream().map(Genero::getId).sorted(Comparator.naturalOrder()).toList();
		return new FilmeFormulario(filme.getId(), filme.getTitulo(), filme.getAnoLancamento(),
				filme.getDuracaoMin(), filme.getSinopse(), filme.getImagemUrl(), filme.getLinkStreaming(),
				filme.getPlataforma(), filme.getClassificacao().getId(), generoIds,
				filme.getCriadoEm(), filme.getAtualizadoEm(), minhaNota);
	}
}
