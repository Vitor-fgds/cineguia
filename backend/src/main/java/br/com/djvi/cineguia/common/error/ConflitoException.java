package br.com.djvi.cineguia.common.error;

import java.util.Map;

/**
 * Regra de negócio em conflito (RN05 título+ano repetido, RN06 gênero em uso). Vira 409.
 * {@code erros} é opcional: campo -> mensagem, como na validação.
 */
public class ConflitoException extends RuntimeException {

	private final Map<String, String> erros;

	public ConflitoException(String mensagem) {
		this(mensagem, Map.of());
	}

	public ConflitoException(String mensagem, Map<String, String> erros) {
		super(mensagem);
		this.erros = erros;
	}

	public Map<String, String> getErros() {
		return erros;
	}
}
