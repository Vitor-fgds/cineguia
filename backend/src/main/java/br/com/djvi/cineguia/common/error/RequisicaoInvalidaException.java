package br.com.djvi.cineguia.common.error;

import java.util.Map;

/**
 * Parâmetros ou referências da requisição não fazem sentido. Vira 400.
 * {@code erros} é opcional: campo -> mensagem, como na validação.
 */
public class RequisicaoInvalidaException extends RuntimeException {

	private final Map<String, String> erros;

	public RequisicaoInvalidaException(String mensagem) {
		this(mensagem, Map.of());
	}

	public RequisicaoInvalidaException(String mensagem, Map<String, String> erros) {
		super(mensagem);
		this.erros = erros;
	}

	public Map<String, String> getErros() {
		return erros;
	}
}
