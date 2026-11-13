package br.com.djvi.cineguia.filme.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Cadastro e edição de filme (RF13, RF15). Limites iguais aos do banco; mensagens do protótipo.
 * A capa aceita {@code https://...} ou um caminho servido pela aplicação ({@code /capas/...},
 * {@code /uploads/...}); {@code http://} não entra porque a CSP só libera imagens por HTTPS.
 */
public record FilmeRequest(
		@NotBlank(message = "Informe o título do filme.")
		@Size(max = 150, message = "O título pode ter no máximo 150 caracteres.")
		String titulo,

		@NotNull(message = "Informe o ano de lançamento.")
		@Min(value = 1888, message = "Use um ano entre 1888 e 2100.")
		@Max(value = 2100, message = "Use um ano entre 1888 e 2100.")
		Integer anoLancamento,

		@Min(value = 1, message = "Use um número de minutos entre 1 e 1000.")
		@Max(value = 1000, message = "Use um número de minutos entre 1 e 1000.")
		Integer duracaoMin,

		@NotBlank(message = "Escreva a sinopse.")
		String sinopse,

		@NotBlank(message = "Informe a URL da imagem da capa.")
		@Size(max = 500, message = "A URL da capa pode ter no máximo 500 caracteres.")
		@Pattern(regexp = "^(https://\\S+|/(capas|uploads)/(?!\\S*\\.\\.)\\S+)$",
				message = "A capa deve começar com https://, /capas/ ou /uploads/.")
		String imagemUrl,

		@NotBlank(message = "Informe o link de streaming.")
		@Size(max = 500, message = "O link pode ter no máximo 500 caracteres.")
		@Pattern(regexp = "^https?://[^\\s/]+\\.\\S+$", flags = Pattern.Flag.CASE_INSENSITIVE,
				message = "O link deve começar com http:// ou https://, como https://plataforma.com/filme.")
		String linkStreaming,

		@Size(max = 50, message = "A plataforma pode ter no máximo 50 caracteres.")
		String plataforma,

		@NotEmpty(message = "Escolha ao menos um gênero.")
		List<@NotNull(message = "Escolha ao menos um gênero.") Integer> generoIds,

		@NotNull(message = "Escolha uma classificação.")
		Integer classificacaoId) {

	/** Tira espaços das pontas antes de validar; plataforma em branco vira nula. */
	public FilmeRequest {
		titulo = strip(titulo);
		sinopse = strip(sinopse);
		imagemUrl = strip(imagemUrl);
		linkStreaming = strip(linkStreaming);
		plataforma = strip(plataforma);
		if (plataforma != null && plataforma.isEmpty()) {
			plataforma = null;
		}
		if (generoIds != null) {
			generoIds = generoIds.stream().distinct().toList();
		}
	}

	private static String strip(String valor) {
		return valor == null ? null : valor.strip();
	}
}
