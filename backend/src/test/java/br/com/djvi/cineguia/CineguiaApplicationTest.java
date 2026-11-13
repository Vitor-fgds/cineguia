package br.com.djvi.cineguia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.classificacao.ClassificacaoRepository;
import br.com.djvi.cineguia.genero.GeneroRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Se o contexto sobe, o Flyway aplicou V1 e V2 e o Hibernate (ddl-auto=validate)
 * confirmou que as entidades batem com as tabelas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class CineguiaApplicationTest {

	@Autowired
	ClassificacaoRepository classificacoes;

	@Autowired
	GeneroRepository generos;

	@Autowired
	MockMvc mvc;

	@Test
	void temAsSeisClassificacoesDeReferencia() {
		assertThat(classificacoes.count()).isEqualTo(6);
	}

	@Test
	void temOsDozeGenerosDeReferencia() {
		assertThat(generos.count()).isEqualTo(12);
	}

	@Test
	void saudeResponde() throws Exception {
		mvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void restoDaApiFicaFechadoForaDoDev() throws Exception {
		mvc.perform(get("/api/filmes")).andExpect(status().isForbidden());
	}
}
