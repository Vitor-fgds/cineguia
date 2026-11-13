package br.com.djvi.cineguia;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.djvi.cineguia.admin.Administrador;
import br.com.djvi.cineguia.admin.AdministradorRepository;
import br.com.djvi.cineguia.avaliacao.Avaliacao;
import br.com.djvi.cineguia.avaliacao.AvaliacaoRepository;
import br.com.djvi.cineguia.classificacao.ClassificacaoRepository;
import br.com.djvi.cineguia.filme.Filme;
import br.com.djvi.cineguia.filme.FilmeRepository;
import br.com.djvi.cineguia.genero.GeneroRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/** Confere o mapeamento de ponta a ponta: filme, gêneros (N:N) e a nota média (@Formula). */
@SpringBootTest
@AutoConfigureMockMvc // mesma configuração da outra classe: o contexto (e o container) é reaproveitado
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@Transactional // cada teste desfaz o que gravou
class PersistenciaTest {

	@Autowired
	FilmeRepository filmes;

	@Autowired
	AvaliacaoRepository avaliacoes;

	@Autowired
	AdministradorRepository administradores;

	@Autowired
	ClassificacaoRepository classificacoes;

	@Autowired
	GeneroRepository generos;

	@Autowired
	EntityManager em;

	@Test
	void notaEhAMediaDasAvaliacoesEFilmeSemAvaliacaoTemNotaNula() {
		var classificacao = classificacoes.findAll().getFirst();
		var genero = generos.findAll().getFirst();
		var ana = administradores.save(new Administrador("Ana", "ana@teste.local", "$2a$10$hash"));
		var bia = administradores.save(new Administrador("Bia", "bia@teste.local", "$2a$10$hash"));

		var avaliado = novoFilme("Filme avaliado", classificacao);
		avaliado.getGeneros().add(genero);
		filmes.save(avaliado);
		var semNota = filmes.save(novoFilme("Filme sem nota", classificacao));
		avaliacoes.save(new Avaliacao(avaliado, ana, new BigDecimal("8.0")));
		avaliacoes.save(new Avaliacao(avaliado, bia, new BigDecimal("7.0")));

		em.flush();
		em.clear();

		var lido = filmes.findById(avaliado.getId()).orElseThrow();
		assertThat(lido.getNota()).isEqualByComparingTo("7.5");
		assertThat(lido.getGeneros()).extracting("nome").containsExactly(genero.getNome());
		assertThat(lido.getCriadoEm()).isNotNull();
		assertThat(filmes.findById(semNota.getId()).orElseThrow().getNota()).isNull();
	}

	private Filme novoFilme(String titulo, br.com.djvi.cineguia.classificacao.Classificacao classificacao) {
		return new Filme(titulo, "Sinopse de teste.", "https://exemplo.com/capa.jpg",
				"https://exemplo.com/assistir", (short) 2020, classificacao);
	}
}
