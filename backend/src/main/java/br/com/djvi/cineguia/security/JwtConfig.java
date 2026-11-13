package br.com.djvi.cineguia.security;

import br.com.djvi.cineguia.config.CineguiaProperties;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/** Assina (HS256) e valida os JWT da sessão com o {@code JWT_SECRET}. */
@Configuration
public class JwtConfig {

	static final String EMISSOR = "cineguia";

	@Bean
	JwtEncoder jwtEncoder(CineguiaProperties props) {
		return NimbusJwtEncoder.withSecretKey(chave(props)).algorithm(MacAlgorithm.HS256).build();
	}

	@Bean
	JwtDecoder jwtDecoder(CineguiaProperties props) {
		var decoder = NimbusJwtDecoder.withSecretKey(chave(props)).macAlgorithm(MacAlgorithm.HS256).build();
		decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(EMISSOR));
		return decoder;
	}

	private static SecretKey chave(CineguiaProperties props) {
		byte[] bytes;
		try {
			bytes = Base64.getDecoder().decode(props.jwtSecret().strip());
		} catch (IllegalArgumentException e) {
			throw new IllegalStateException("JWT_SECRET precisa estar em Base64 (veja o .env.example).", e);
		}
		if (bytes.length < 32) {
			throw new IllegalStateException(
					"JWT_SECRET precisa ter pelo menos 32 bytes (hoje tem %d). Gere outro: openssl rand -base64 48."
							.formatted(bytes.length));
		}
		return new SecretKeySpec(bytes, "HmacSHA256");
	}
}
