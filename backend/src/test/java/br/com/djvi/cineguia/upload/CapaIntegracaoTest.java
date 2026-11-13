package br.com.djvi.cineguia.upload;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import br.com.djvi.cineguia.admin.AdministradorRepository;
import br.com.djvi.cineguia.admin.SessaoAdmin;
import br.com.djvi.cineguia.security.TokenService;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Upload de capa (RF19): bytes mágicos, limite de 2 MB, sessão e CSRF. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class CapaIntegracaoTest {

	/** PNG de 1×1 pixel. */
	private static final byte[] PNG = Base64.getDecoder().decode(
			"iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==");

	@Autowired
	MockMvc mvc;
	@Autowired
	TokenService tokens;
	@Autowired
	AdministradorRepository administradores;

	SessaoAdmin admin;

	@BeforeEach
	void abrirSessao() throws Exception {
		admin = new SessaoAdmin(mvc, tokens, administradores);
	}

	@Test
	void pngValidoEGravadoEServidoComTipoCerto() throws Exception {
		var resposta = mvc.perform(admin.upload("/api/admin/capas", "arquivo", "capa.png", PNG))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.url").value(org.hamcrest.Matchers.matchesPattern("/uploads/[0-9a-f-]{36}\\.png")))
				.andReturn().getResponse().getContentAsString();
		String url = resposta.replaceAll(".*\"url\":\"([^\"]+)\".*", "$1");

		mvc.perform(get(url))
				.andExpect(status().isOk())
				.andExpect(content().contentType("image/png"))
				.andExpect(header().string("X-Content-Type-Options", "nosniff"));
	}

	@Test
	void bytesFalsosComNomeJpgDao415() throws Exception {
		mvc.perform(admin.upload("/api/admin/capas", "arquivo", "foto.jpg", "isto nao e imagem".getBytes()))
				.andExpect(status().isUnsupportedMediaType())
				.andExpect(jsonPath("$.detail").value("Use uma imagem JPG, PNG ou WebP."));
	}

	@Test
	void semSessaoDa401() throws Exception {
		var csrf = SessaoAdmin.tokenCsrf(mvc);
		mvc.perform(multipart("/api/admin/capas").file(new MockMultipartFile("arquivo", "c.png", "image/png", PNG))
						.cookie(csrf).header("X-XSRF-TOKEN", csrf.getValue()))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void semCsrfDa403() throws Exception {
		mvc.perform(multipart("/api/admin/capas").file(new MockMultipartFile("arquivo", "c.png", "image/png", PNG))
						.cookie(new jakarta.servlet.http.Cookie("CG_SESSAO", tokens.gerar(
								administradores.findAll().getFirst().getId()))))
				.andExpect(status().isForbidden());
	}
}
