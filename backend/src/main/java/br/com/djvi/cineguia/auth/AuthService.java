package br.com.djvi.cineguia.auth;

import br.com.djvi.cineguia.admin.AdministradorRepository;
import br.com.djvi.cineguia.auth.dto.AdminResponse;
import br.com.djvi.cineguia.auth.dto.LoginRequest;
import br.com.djvi.cineguia.common.error.CredenciaisInvalidasException;
import br.com.djvi.cineguia.security.AdminAutenticado;
import br.com.djvi.cineguia.security.LimiteTentativasLogin;
import br.com.djvi.cineguia.security.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

	/** Resultado do login: o administrador (corpo) e o token (vai só no cookie). */
	public record Sessao(AdminResponse admin, String token) {
	}

	private final AuthenticationManager autenticador;
	private final AdministradorRepository administradores;
	private final TokenService tokens;
	private final LimiteTentativasLogin limite;

	public AuthService(AuthenticationManager autenticador, AdministradorRepository administradores,
			TokenService tokens, LimiteTentativasLogin limite) {
		this.autenticador = autenticador;
		this.administradores = administradores;
		this.tokens = tokens;
		this.limite = limite;
	}

	public Sessao login(LoginRequest req, String ip) {
		limite.verificar(ip, req.email());
		try {
			var resultado = autenticador.authenticate(
					UsernamePasswordAuthenticationToken.unauthenticated(req.email(), req.senha()));
			var admin = (AdminAutenticado) resultado.getPrincipal();
			var entidade = administradores.findById(admin.id()).orElseThrow(CredenciaisInvalidasException::new);
			limite.limpar(ip, req.email());
			return new Sessao(AdminResponse.from(entidade), tokens.gerar(entidade.getId()));
		} catch (AuthenticationException e) {
			limite.registrarFalha(ip, req.email());
			throw new CredenciaisInvalidasException();
		}
	}

	public AdminResponse me(Integer id) {
		return administradores.findById(id)
				.map(AdminResponse::from)
				.orElseThrow(() -> new InsufficientAuthenticationException("Administrador não existe mais."));
	}
}
