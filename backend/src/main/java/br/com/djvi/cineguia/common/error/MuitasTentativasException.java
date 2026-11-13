package br.com.djvi.cineguia.common.error;

/** Limite de tentativas de login estourado. Vira 429 com {@code Retry-After}. */
public class MuitasTentativasException extends RuntimeException {

	private final long segundos;

	public MuitasTentativasException(long segundos) {
		super("Muitas tentativas de login. Aguarde %d segundos e tente de novo.".formatted(segundos));
		this.segundos = segundos;
	}

	public long getSegundos() {
		return segundos;
	}
}
