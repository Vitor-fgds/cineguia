package br.com.djvi.cineguia.admin;

import br.com.djvi.cineguia.admin.dto.PainelResponse;
import br.com.djvi.cineguia.admin.dto.PainelResponse.FilmeRecente;
import br.com.djvi.cineguia.classificacao.ClassificacaoRepository;
import br.com.djvi.cineguia.filme.FilmeRepository;
import br.com.djvi.cineguia.genero.GeneroRepository;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Totais do catálogo e os 5 filmes cadastrados por último (RF12). */
@Service
@Transactional(readOnly = true)
public class PainelService {

	/** "Este mês" conta pelo calendário do cineclube, não pelo do servidor. */
	static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

	private final FilmeRepository filmes;
	private final GeneroRepository generos;
	private final ClassificacaoRepository classificacoes;
	private final AdministradorRepository administradores;

	public PainelService(FilmeRepository filmes, GeneroRepository generos,
			ClassificacaoRepository classificacoes, AdministradorRepository administradores) {
		this.filmes = filmes;
		this.generos = generos;
		this.classificacoes = classificacoes;
		this.administradores = administradores;
	}

	public PainelResponse montar() {
		var inicioDoMes = ZonedDateTime.now(FUSO).withDayOfMonth(1).toLocalDate().atStartOfDay(FUSO)
				.toOffsetDateTime();
		var recentes = filmes.findTop5ByOrderByCriadoEmDescIdDesc().stream().map(FilmeRecente::from).toList();
		return new PainelResponse(filmes.count(), filmes.countByCriadoEmGreaterThanEqual(inicioDoMes),
				generos.count(), generos.contarSemFilme(), classificacoes.count(), administradores.count(),
				recentes);
	}
}
