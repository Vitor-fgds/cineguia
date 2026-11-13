package br.com.djvi.cineguia.admin;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.djvi.cineguia.security.TokenService;
import jakarta.servlet.http.Cookie;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Apoio dos testes de admin: monta requisições como o navegador depois do login. O cookie de
 * sessão vem do {@link TokenService} e o CSRF é o real (um GET devolve {@code XSRF-TOKEN},
 * que volta no header {@code X-XSRF-TOKEN}).
 */
public final class SessaoAdmin {

	private final Cookie sessao;
	private final Cookie csrf;

	public SessaoAdmin(MockMvc mvc, TokenService tokens, AdministradorRepository administradores)
			throws Exception {
		this(mvc, tokens, administradores.findAll().getFirst().getId());
	}

	/** Sessão de um administrador específico (testes com mais de um administrador). */
	public SessaoAdmin(MockMvc mvc, TokenService tokens, Integer adminId) throws Exception {
		this.sessao = new Cookie("CG_SESSAO", tokens.gerar(adminId));
		this.csrf = tokenCsrf(mvc);
	}

	/** CSRF válido sem sessão: serve para provar que a rota responde 401 e não 403. */
	public static Cookie tokenCsrf(MockMvc mvc) throws Exception {
		var cookie = mvc.perform(MockMvcRequestBuilders.get("/api/auth/me")).andReturn().getResponse().getCookie("XSRF-TOKEN");
		assertThat(cookie).as("cookie XSRF-TOKEN emitido em GET").isNotNull();
		return cookie;
	}

	public MockHttpServletRequestBuilder get(String url, Object... vars) {
		return MockMvcRequestBuilders.get(url, vars).cookie(sessao);
	}

	public MockHttpServletRequestBuilder post(String url, String json) {
		return comCorpo(MockMvcRequestBuilders.post(url), json);
	}

	/** Envio multipart (capa) com sessão e CSRF. */
	public org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder upload(String url, String campo, String nome, byte[] bytes) {
		return MockMvcRequestBuilders.multipart(url)
				.file(new org.springframework.mock.web.MockMultipartFile(campo, nome, "image/jpeg", bytes))
				.cookie(sessao, csrf).header("X-XSRF-TOKEN", csrf.getValue());
	}

	public MockHttpServletRequestBuilder put(String url, String json) {
		return comCorpo(MockMvcRequestBuilders.put(url), json);
	}

	public MockHttpServletRequestBuilder delete(String url, Object... vars) {
		return MockMvcRequestBuilders.delete(url, vars).cookie(sessao, csrf).header("X-XSRF-TOKEN", csrf.getValue());
	}

	private MockHttpServletRequestBuilder comCorpo(MockHttpServletRequestBuilder req, String json) {
		return req.cookie(sessao, csrf).header("X-XSRF-TOKEN", csrf.getValue())
				.contentType(MediaType.APPLICATION_JSON).content(json);
	}
}
