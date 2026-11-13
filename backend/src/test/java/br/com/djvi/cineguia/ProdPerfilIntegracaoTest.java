package br.com.djvi.cineguia;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Perfil prod: Swagger fica fora do ar mesmo com SPRINGDOC_ENABLED=true. */
@SpringBootTest(properties = "SPRINGDOC_ENABLED=true")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles({"test", "prod"})
class ProdPerfilIntegracaoTest {

	@Autowired
	MockMvc mvc;

	@ParameterizedTest
	@ValueSource(strings = {"/v3/api-docs", "/swagger-ui.html", "/swagger-ui/index.html"})
	void swaggerNaoExisteEmProducao(String caminho) throws Exception {
		mvc.perform(get(caminho)).andExpect(status().isNotFound());
	}
}
