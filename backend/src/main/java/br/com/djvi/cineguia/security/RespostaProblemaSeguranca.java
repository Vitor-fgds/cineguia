package br.com.djvi.cineguia.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;
import tools.jackson.databind.json.JsonMapper;

/** 401 e 403 do Spring Security em JSON {@code application/problem+json}, nunca redirect. */
@Component
public class RespostaProblemaSeguranca implements AuthenticationEntryPoint, AccessDeniedHandler {

	private final JsonMapper json;
	private final CookieSessao cookies;

	public RespostaProblemaSeguranca(JsonMapper json, CookieSessao cookies) {
		this.json = json;
		this.cookies = cookies;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException ex) throws IOException {
		// Se veio um cookie (inválido ou expirado), apaga: o navegador não o reenvia à toa.
		if (WebUtils.getCookie(request, CookieSessao.NOME) != null) {
			response.addHeader(HttpHeaders.SET_COOKIE, cookies.apagar().toString());
		}
		escrever(request, response, HttpStatus.UNAUTHORIZED, "Não autenticado",
				"Faça login para continuar.");
	}

	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response,
			AccessDeniedException ex) throws IOException {
		if (ex instanceof CsrfException) {
			escrever(request, response, HttpStatus.FORBIDDEN, "Token CSRF inválido",
					"Token CSRF ausente ou inválido. Recarregue a página e tente de novo.");
		} else {
			escrever(request, response, HttpStatus.FORBIDDEN, "Acesso negado",
					"Você não tem permissão para esta ação.");
		}
	}

	private void escrever(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
			String titulo, String detalhe) throws IOException {
		var corpo = new LinkedHashMap<String, Object>();
		corpo.put("type", "about:blank");
		corpo.put("title", titulo);
		corpo.put("status", status.value());
		corpo.put("detail", detalhe);
		corpo.put("instance", request.getRequestURI());

		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(json.writeValueAsString(corpo));
	}
}
