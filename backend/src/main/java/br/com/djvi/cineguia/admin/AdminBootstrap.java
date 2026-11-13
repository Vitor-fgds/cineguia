package br.com.djvi.cineguia.admin;

import br.com.djvi.cineguia.config.CineguiaProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cria o administrador inicial (variáveis {@code ADMIN_*}) quando a tabela está vazia.
 * Roda de novo sem duplicar. A senha só é gravada como BCrypt (RN08) e nunca vai para o log.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AdminBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
	private static final int SENHA_MINIMA_EM_PROD = 10;
	/** Senha de demonstração do protótipo e do SQL de demo: pública, nunca vale em produção. */
	private static final String SENHA_DE_DEMONSTRACAO = "cineguia123";

	private final AdministradorRepository administradores;
	private final PasswordEncoder encoder;
	private final CineguiaProperties props;
	private final Environment ambiente;

	public AdminBootstrap(AdministradorRepository administradores, PasswordEncoder encoder,
			CineguiaProperties props, Environment ambiente) {
		this.administradores = administradores;
		this.encoder = encoder;
		this.props = props;
		this.ambiente = ambiente;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (administradores.count() > 0) {
			return;
		}
		var dados = props.admin();
		if (ambiente.acceptsProfiles(Profiles.of("prod")) && dados.senha().length() < SENHA_MINIMA_EM_PROD) {
			throw new IllegalStateException(
					"ADMIN_SENHA precisa ter pelo menos %d caracteres em produção.".formatted(SENHA_MINIMA_EM_PROD));
		}
		if (ambiente.acceptsProfiles(Profiles.of("prod")) && SENHA_DE_DEMONSTRACAO.equals(dados.senha())) {
			throw new IllegalStateException("ADMIN_SENHA não pode ser a senha de demonstração. Invente outra.");
		}
		var email = dados.email().strip();
		administradores.save(new Administrador(dados.nome().strip(), email, encoder.encode(dados.senha())));
		log.info("Administrador inicial criado: {}", email);
	}
}
