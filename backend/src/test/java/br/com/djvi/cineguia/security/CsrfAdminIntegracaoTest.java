package br.com.djvi.cineguia.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import br.com.djvi.cineguia.admin.AdministradorRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * O JWT vem de cookie e o resource server isenta de CSRF quem tem token; a segunda verificação
 * em {@link SegurancaConfig} precisa barrar toda alteração feita só com o cookie de sessão.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class CsrfAdminIntegracaoTest {

	@Autowired
	MockMvc mvc;
	@Autowired
	TokenService tokens;
	@Autowired
	AdministradorRepository administradores;

	private Cookie sessao() {
		return new Cookie("CG_SESSAO", tokens.gerar(administradores.findAll().getFirst().getId()));
	}

	@ParameterizedTest
	@ValueSource(strings = {"POST", "PUT", "DELETE"})
	void alteracaoSoComCookieDeSessaoDa403(String metodo) throws Exception {
		MockHttpServletRequestBuilder req = switch (metodo) {
			case "POST" -> post("/api/admin/generos");
			case "PUT" -> put("/api/admin/generos/1");
			default -> delete("/api/admin/generos/1");
		};
		mvc.perform(req.cookie(sessao()).contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"X\"}"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.title").value("Token CSRF inválido"));
	}

	@Test
	void tokenCsrfDiferenteDoCookieDa403() throws Exception {
		var csrf = br.com.djvi.cineguia.admin.SessaoAdmin.tokenCsrf(mvc);
		mvc.perform(post("/api/admin/generos").cookie(sessao(), csrf).header("X-XSRF-TOKEN", "outro-valor")
						.contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"X\"}"))
				.andExpect(status().isForbidden());
	}
}
