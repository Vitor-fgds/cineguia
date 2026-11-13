package br.com.djvi.cineguia.common.error;

/** Registro pedido não existe. Vira 404. */
public class RecursoNaoEncontradoException extends RuntimeException {

	public RecursoNaoEncontradoException(String mensagem) {
		super(mensagem);
	}
}
