package br.com.djvi.cineguia;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Frontend empacotado: rotas do React recebem o index.html; /api e arquivos ausentes dão 404. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class SpaFallbackIntegracaoTest {

	@Autowired
	MockMvc mvc;

	@ParameterizedTest
	@ValueSource(strings = {"/filmes/3", "/generos", "/admin/filmes", "/admin/login"})
	void rotasDoReactDevolvemOIndex(String rota) throws Exception {
		mvc.perform(get(rota)).andExpect(status().isOk()).andExpect(content().string(containsString("CineGuia")));
	}

	@ParameterizedTest
	@ValueSource(strings = {"/assets/nao-existe.js", "/uploads/nao-existe.jpg", "/favicon-que-nao-existe.svg"})
	void arquivosAusentesDao404(String caminho) throws Exception {
		mvc.perform(get(caminho)).andExpect(status().isNotFound());
	}

	@Test
	void rotaDeApiInexistenteNaoViraIndex() throws Exception {
		mvc.perform(get("/api/nao-existe")).andExpect(status().isNotFound())
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("<html"))));
	}

	@Test
	void apiAdminContinuaProtegida() throws Exception {
		mvc.perform(get("/api/admin/filmes")).andExpect(status().isUnauthorized());
	}

	@Test
	void healthContinuaUp() throws Exception {
		mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
	}
}
