package br.com.djvi.cineguia.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * RN09: renovação deslizante. Se o administrador autenticado usa um token emitido há mais de
 * {@link TokenService#RENOVAR_APOS}, a resposta traz um cookie novo de 30 min: a sessão só
 * expira após 30 min sem uso. Não é um {@code @Component}: entra só na cadeia de segurança.
 */
class RenovacaoSessaoFilter extends OncePerRequestFilter {

	private final TokenService tokens;
	private final CookieSessao cookies;

	RenovacaoSessaoFilter(TokenService tokens, CookieSessao cookies) {
		this.tokens = tokens;
		this.cookies = cookies;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain chain) throws ServletException, IOException {
		if (precisaRenovar(request)
				&& SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken auth
				&& tokenAntigo(auth)) {
			var novo = tokens.gerar(Integer.valueOf(auth.getToken().getSubject()));
			response.addHeader(HttpHeaders.SET_COOKIE, cookies.criar(novo).toString());
		}
		chain.doFilter(request, response);
	}

	/** O logout apaga o cookie; renovar na mesma resposta o desfaria. */
	private static boolean precisaRenovar(HttpServletRequest request) {
		return !(HttpMethod.POST.matches(request.getMethod())
				&& "/api/auth/logout".equals(request.getRequestURI()));
	}

	private static boolean tokenAntigo(JwtAuthenticationToken auth) {
		Instant emitido = auth.getToken().getIssuedAt();
		return emitido != null && emitido.isBefore(Instant.now().minus(TokenService.RENOVAR_APOS));
	}
}
