package br.com.djvi.cineguia.security;

import java.time.Duration;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Emite o JWT da sessão: {@code sub} = id do administrador, validade de 30 minutos. */
@Service
public class TokenService {

	public static final Duration VALIDADE = Duration.ofMinutes(30);

	/** RN09: o cookie só é reemitido quando o token já tem mais de 5 min (evita um token novo por requisição). */
	public static final Duration RENOVAR_APOS = Duration.ofMinutes(5);

	private final JwtEncoder encoder;

	public TokenService(JwtEncoder encoder) {
		this.encoder = encoder;
	}

	public String gerar(Integer adminId) {
		var agora = Instant.now();
		var claims = JwtClaimsSet.builder()
				.issuer(JwtConfig.EMISSOR)
				.subject(String.valueOf(adminId))
				.issuedAt(agora)
				.expiresAt(agora.plus(VALIDADE))
				.build();
		var cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
		return encoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
	}
}
