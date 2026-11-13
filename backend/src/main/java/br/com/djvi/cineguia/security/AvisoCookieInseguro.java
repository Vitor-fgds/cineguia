package br.com.djvi.cineguia.security;

import br.com.djvi.cineguia.config.CineguiaProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

/** Avisa no log quando o perfil prod roda com cookie de sessão sem o atributo Secure. */
@Component
public class AvisoCookieInseguro implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AvisoCookieInseguro.class);

	private final CineguiaProperties props;
	private final Environment ambiente;

	public AvisoCookieInseguro(CineguiaProperties props, Environment ambiente) {
		this.props = props;
		this.ambiente = ambiente;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (!props.cookieSecure() && ambiente.acceptsProfiles(Profiles.of("prod"))) {
			log.warn("COOKIE_SECURE=false em produção: o cookie de sessão trafega sem Secure. "
					+ "Só aceitável no Docker local em http://localhost; na Railway use true.");
		}
	}
}
