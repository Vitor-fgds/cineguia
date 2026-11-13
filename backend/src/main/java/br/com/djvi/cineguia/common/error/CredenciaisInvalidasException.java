package br.com.djvi.cineguia.common.error;

/** Login recusado. A mensagem é sempre a mesma: não revela se o e-mail existe. Vira 401. */
public class CredenciaisInvalidasException extends RuntimeException {

	public CredenciaisInvalidasException() {
		super("E-mail ou senha incorretos.");
	}
}
