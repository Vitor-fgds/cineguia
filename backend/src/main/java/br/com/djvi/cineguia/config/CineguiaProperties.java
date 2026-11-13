package br.com.djvi.cineguia.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Propriedades do bloco {@code cineguia} do application.yml.
 * Valor em branco derruba a partida com a mensagem do campo que faltou.
 */
@Validated
@ConfigurationProperties("cineguia")
public record CineguiaProperties(
		@NotBlank String jwtSecret,
		@NotNull @Valid Admin admin,
		boolean seedDemo,
		boolean cookieSecure,
		List<String> corsOrigins,
		@NotBlank String uploadDir,
		String clientIpHeader) {

	public record Admin(@NotBlank String nome, @NotBlank String email, @NotBlank String senha) {
	}
}
