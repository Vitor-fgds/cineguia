package br.com.djvi.cineguia.common.error;

/** Gênero ou classificação com filmes vinculados não pode ser excluído (RN06). Vira 409. */
public class EmUsoException extends RuntimeException {

	private final long qtdFilmes;

	public EmUsoException(String mensagem, long qtdFilmes) {
		super(mensagem);
		this.qtdFilmes = qtdFilmes;
	}

	public long getQtdFilmes() {
		return qtdFilmes;
	}
}
