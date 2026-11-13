package br.com.djvi.cineguia.common.error;

/** Parâmetros da requisição não fazem sentido juntos. Vira 400. */
public class RequisicaoInvalidaException extends RuntimeException {

	public RequisicaoInvalidaException(String mensagem) {
		super(mensagem);
	}
}
