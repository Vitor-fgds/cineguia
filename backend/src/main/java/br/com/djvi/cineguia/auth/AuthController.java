package br.com.djvi.cineguia.auth;

import br.com.djvi.cineguia.auth.dto.AdminResponse;
import br.com.djvi.cineguia.auth.dto.LoginRequest;
import br.com.djvi.cineguia.security.CookieSessao;
import br.com.djvi.cineguia.security.IpCliente;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Login do administrador por cookie de sessão")
public class AuthController {

	private final AuthService service;
	private final CookieSessao cookies;
	private final IpCliente ipCliente;

	public AuthController(AuthService service, CookieSessao cookies, IpCliente ipCliente) {
		this.service = service;
		this.cookies = cookies;
		this.ipCliente = ipCliente;
	}

	@PostMapping("/login")
	public ResponseEntity<AdminResponse> login(@Valid @RequestBody LoginRequest req, HttpServletRequest http) {
		var sessao = service.login(req, ipCliente.de(http));
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, cookies.criar(sessao.token()).toString())
				.body(sessao.admin());
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout() {
		return ResponseEntity.noContent()
				.header(HttpHeaders.SET_COOKIE, cookies.apagar().toString())
				.build();
	}

	@GetMapping("/me")
	public AdminResponse me(@AuthenticationPrincipal Jwt jwt) {
		return service.me(Integer.valueOf(jwt.getSubject()));
	}
}
