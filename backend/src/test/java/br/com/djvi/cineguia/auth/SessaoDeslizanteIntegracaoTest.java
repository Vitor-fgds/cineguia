package br.com.djvi.cineguia.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import br.com.djvi.cineguia.admin.AdministradorRepository;
import br.com.djvi.cineguia.admin.SessaoAdmin;
import jakarta.servlet.http.Cookie;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** RN09: a sessão só expira após 30 min sem uso (cookie renovado a cada uso, após 5 min). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class SessaoDeslizanteIntegracaoTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	JwtEncoder encoder;

	@Autowired
	JwtDecoder decoder;

	@Autowired
	AdministradorRepository administradores;

	@Test
	void tokenComMaisDe5MinutosEReemitidoComValidadeDe30() throws Exception {
		var antes = Instant.now();
		var resposta = mvc.perform(get("/api/auth/me").cookie(cookie(emitidoHa(Duration.ofMinutes(6)))))
				.andExpect(status().isOk())
				.andReturn().getResponse();

		var renovado = cookieDaSessao(resposta);
		assertThat(renovado).isNotNull().contains("Max-Age=1800", "HttpOnly", "SameSite=Strict");
		var token = renovado.substring("CG_SESSAO=".length(), renovado.indexOf(';'));
		var jwt = decoder.decode(token);
		assertThat(jwt.getIssuedAt()).isAfterOrEqualTo(antes.minusSeconds(1));
		assertThat(jwt.getExpiresAt()).isAfter(antes.plus(Duration.ofMinutes(29)));

		// O token novo vale como sessão.
		mvc.perform(get("/api/auth/me").cookie(cookie(token))).andExpect(status().isOk());
	}

	@Test
	void tokenRecenteNaoERenovado() throws Exception {
		var resposta = mvc.perform(get("/api/auth/me").cookie(cookie(emitidoHa(Duration.ofMinutes(1)))))
				.andExpect(status().isOk())
				.andReturn().getResponse();

		assertThat(cookieDaSessao(resposta)).isNull();
	}

	@Test
	void tokenVencidoDa401EApagaOCookie() throws Exception {
		// Emitido há 40 min: venceu há 10 (além da tolerância de 60 s do decodificador).
		var resposta = mvc.perform(get("/api/auth/me").cookie(cookie(emitidoHa(Duration.ofMinutes(40)))))
				.andExpect(status().isUnauthorized())
				.andReturn().getResponse();

		assertThat(cookieDaSessao(resposta)).contains("Max-Age=0");
	}

	@Test
	void logoutComTokenAntigoApagaOCookieSemRenovar() throws Exception {
		var csrf = SessaoAdmin.tokenCsrf(mvc);
		var resposta = mvc.perform(post("/api/auth/logout")
						.cookie(cookie(emitidoHa(Duration.ofMinutes(10))), csrf)
						.header("X-XSRF-TOKEN", csrf.getValue()))
				.andExpect(status().isNoContent())
				.andReturn().getResponse();

		List<String> cookies = resposta.getHeaders(HttpHeaders.SET_COOKIE).stream()
				.filter(c -> c.startsWith("CG_SESSAO=")).toList();
		assertThat(cookies).hasSize(1);
		assertThat(cookies.getFirst()).contains("Max-Age=0");
	}

	/** Mesmo emissor, chave e algoritmo do login, mas com {@code iat}/{@code exp} escolhidos pelo teste. */
	private String emitidoHa(Duration idade) {
		var emissao = Instant.now().minus(idade);
		var claims = JwtClaimsSet.builder()
				.issuer("cineguia")
				.subject(String.valueOf(administradores.findAll().getFirst().getId()))
				.issuedAt(emissao)
				.expiresAt(emissao.plus(Duration.ofMinutes(30)))
				.build();
		return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();
	}

	private static Cookie cookie(String token) {
		return new Cookie("CG_SESSAO", token);
	}

	private static String cookieDaSessao(MockHttpServletResponse resposta) {
		return resposta.getHeaders(HttpHeaders.SET_COOKIE).stream()
				.filter(c -> c.startsWith("CG_SESSAO=")).findFirst().orElse(null);
	}
}
