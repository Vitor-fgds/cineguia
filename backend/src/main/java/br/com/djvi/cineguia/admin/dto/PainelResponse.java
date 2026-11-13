package br.com.djvi.cineguia.admin.dto;

import br.com.djvi.cineguia.filme.Filme;
import br.com.djvi.cineguia.filme.dto.FilmeResumo;
import br.com.djvi.cineguia.filme.dto.Referencia;
import java.time.OffsetDateTime;
import java.util.List;

/** Números e filmes recentes do painel do administrador (RF12). */
public record PainelResponse(
		long filmes,
		long filmesNoMes,
		long generos,
		long generosSemFilme,
		long classificacoes,
		long administradores,
		List<FilmeRecente> recentes) {

	/** Linha da tabela "Filmes cadastrados por último". */
	public record FilmeRecente(
			Integer id,
			String titulo,
			Short anoLancamento,
			String imagemUrl,
			Referencia classificacao,
			List<Referencia> generos,
			OffsetDateTime criadoEm) {

		public static FilmeRecente from(Filme filme) {
			return new FilmeRecente(filme.getId(), filme.getTitulo(), filme.getAnoLancamento(),
					filme.getImagemUrl(), FilmeResumo.classificacaoDe(filme), FilmeResumo.generosDe(filme),
					filme.getCriadoEm());
		}
	}
}
