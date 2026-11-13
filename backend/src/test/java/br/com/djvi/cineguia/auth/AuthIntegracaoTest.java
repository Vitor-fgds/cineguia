package br.com.djvi.cineguia.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import br.com.djvi.cineguia.admin.AdminBootstrap;
import br.com.djvi.cineguia.admin.AdministradorRepository;
import jakarta.servlet.http.Cookie;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Login, cookie de sessão, CSRF, limite de tentativas e bootstrap do administrador. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class AuthIntegracaoTest {

	private static final String EMAIL = "admin@teste.local";
	private static final String SENHA = "senha-de-teste-123";
	private static final String MENSAGEM_GENERICA = "E-mail ou senha incorretos.";

	// Cada teste usa um IP próprio: o limite de tentativas é por IP + e-mail.
	private static final AtomicInteger PROXIMO_IP = new AtomicInteger(1);

	@Autowired
	MockMvc mvc;

	@Autowired
	AdministradorRepository administradores;

	@Autowired
	AdminBootstrap bootstrap;

	@Autowired
	PasswordEncoder encoder;

	private record Csrf(Cookie cookie, String token) {
	}

	/** Pega o token como o navegador: um GET devolve o cookie XSRF-TOKEN, que volta no header. */
	private Csrf csrf() throws Exception {
		MvcResult r = mvc.perform(get("/api/auth/me")).andReturn();
		Cookie cookie = r.getResponse().getCookie("XSRF-TOKEN");
		assertThat(cookie).as("cookie XSRF-TOKEN emitido em GET").isNotNull();
		return new Csrf(cookie, cookie.getValue());
	}

	private MockHttpServletRequestBuilder login(String email, String senha, String ip, Csrf csrf) {
		var req = post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email, senha))
				.with(r -> {
					r.setRemoteAddr(ip);
					return r;
				});
		if (csrf != null) {
			req.cookie(csrf.cookie()).header("X-XSRF-TOKEN", csrf.token());
		}
		return req;
	}

	private static String novoIp() {
		return "10.0.0." + PROXIMO_IP.getAndIncrement();
	}

	@Test
	void loginCertoDevolveCookieHttpOnlySameSiteStrictESessaoValida() throws Exception {
		var csrf = csrf();
		MvcResult r = mvc.perform(login(EMAIL, SENHA, novoIp(), csrf))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(EMAIL))
				.andExpect(jsonPath("$.token").doesNotExist())
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("CG_SESSAO=")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("SameSite=Strict")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Path=/")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=1800")))
				.andReturn();

		Cookie sessao = r.getResponse().getCookie("CG_SESSAO");
		assertThat(sessao).isNotNull();
		assertThat(r.getResponse().getContentAsString()).doesNotContain(sessao.getValue());

		mvc.perform(get("/api/auth/me").cookie(sessao))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(EMAIL));
	}

	@Test
	void senhaErradaEEmailInexistenteDaoARespostaIdentica() throws Exception {
		var csrf = csrf();
		String ip = novoIp();
		String comSenhaErrada = mvc.perform(login(EMAIL, "senha-errada-xyz", ip, csrf))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value(MENSAGEM_GENERICA))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, not(containsString("CG_SESSAO"))))
				.andReturn().getResponse().getContentAsString();
		String comEmailInexistente = mvc.perform(login("ninguem@teste.local", SENHA, ip, csrf))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value(MENSAGEM_GENERICA))
				.andReturn().getResponse().getContentAsString();

		assertThat(comEmailInexistente).isEqualTo(comSenhaErrada);
	}

	@Test
	void semCookieDaProblemDetail401() throws Exception {
		mvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(401));
		mvc.perform(get("/api/admin/painel"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void cookieInvalidoDa401EApagaOCookie() throws Exception {
		var resposta = mvc.perform(get("/api/auth/me").cookie(new Cookie("CG_SESSAO", "token.invalido.aqui")))
				.andExpect(status().isUnauthorized())
				.andReturn().getResponse();

		// Há mais de um Set-Cookie (o XSRF-TOKEN também vem): procura o da sessão.
		assertThat(resposta.getHeaders(HttpHeaders.SET_COOKIE))
				.anyMatch(c -> c.startsWith("CG_SESSAO=;") && c.contains("Max-Age=0"));
	}

	@Test
	void semCsrfDa403EmProblemDetail() throws Exception {
		mvc.perform(login(EMAIL, SENHA, novoIp(), null))
				.andExpect(status().isForbidden())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(403));
	}

	@Test
	void aSextaTentativaErradaDa429MesmoComSenhaCerta() throws Exception {
		var csrf = csrf();
		String ip = novoIp();
		for (int i = 0; i < 5; i++) {
			mvc.perform(login(EMAIL, "errada-" + i, ip, csrf)).andExpect(status().isUnauthorized());
		}
		mvc.perform(login(EMAIL, SENHA, ip, csrf))
				.andExpect(status().isTooManyRequests())
				.andExpect(header().exists(HttpHeaders.RETRY_AFTER))
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void logoutApagaOCookie() throws Exception {
		var csrf = csrf();
		mvc.perform(post("/api/auth/logout").cookie(csrf.cookie()).header("X-XSRF-TOKEN", csrf.token()))
				.andExpect(status().isNoContent())
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("CG_SESSAO=;")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));
	}

	@Test
	void respostasTrazemCabecalhosDeSeguranca() throws Exception {
		mvc.perform(get("/actuator/health"))
				.andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
				.andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
				.andExpect(header().string("X-Content-Type-Options", "nosniff"))
				.andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"));
	}

	@Test
	void bootstrapNaoDuplicaOAdminEGuardaSoOHashBCrypt() throws Exception {
		bootstrap.run(new DefaultApplicationArguments());
		bootstrap.run(new DefaultApplicationArguments());

		var todos = administradores.findAll();
		assertThat(todos).hasSize(1);
		var admin = todos.getFirst();
		assertThat(admin.getEmail()).isEqualTo(EMAIL);
		assertThat(admin.getSenhaHash()).startsWith("$2").isNotEqualTo(SENHA);
		assertThat(encoder.matches(SENHA, admin.getSenhaHash())).isTrue();
	}
}
