package br.com.djvi.cineguia.security;

import br.com.djvi.cineguia.config.CineguiaProperties;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** Monta o cookie {@code CG_SESSAO}: HttpOnly, SameSite=Strict e Secure conforme {@code COOKIE_SECURE}. */
@Component
public class CookieSessao {

	public static final String NOME = "CG_SESSAO";

	private final boolean seguro;

	public CookieSessao(CineguiaProperties props) {
		this.seguro = props.cookieSecure();
	}

	public ResponseCookie criar(String token) {
		return base(token).maxAge(TokenService.VALIDADE).build();
	}

	public ResponseCookie apagar() {
		return base("").maxAge(0).build();
	}

	private ResponseCookie.ResponseCookieBuilder base(String valor) {
		return ResponseCookie.from(NOME, valor)
				.httpOnly(true)
				.secure(seguro)
				.sameSite("Strict")
				.path("/");
	}
}
