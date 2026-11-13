package br.com.djvi.cineguia.admin;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** RN01: toda rota de /api/admin responde 401 em ProblemDetail sem login. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class AdminRotasIntegracaoTest {

	@Autowired
	MockMvc mvc;

	@ParameterizedTest(name = "{0} {1} sem login -> 401")
	@CsvSource({
			"GET,/api/admin/painel",
			"GET,/api/admin/filmes/1",
			"POST,/api/admin/filmes",
			"PUT,/api/admin/filmes/1",
			"DELETE,/api/admin/filmes/1",
			"POST,/api/admin/generos",
			"PUT,/api/admin/generos/1",
			"DELETE,/api/admin/generos/1",
			"POST,/api/admin/classificacoes",
			"PUT,/api/admin/classificacoes/1",
			"DELETE,/api/admin/classificacoes/1"})
	void semLoginDa401(String metodo, String rota) throws Exception {
		// Com CSRF válido: sem ele a resposta seria 403 e o teste não provaria a autenticação.
		var csrf = SessaoAdmin.tokenCsrf(mvc);
		mvc.perform(request(HttpMethod.valueOf(metodo), rota)
						.cookie(csrf).header("X-XSRF-TOKEN", csrf.getValue())
						.contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(401));
	}
}
