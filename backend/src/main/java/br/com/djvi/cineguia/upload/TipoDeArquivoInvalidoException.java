package br.com.djvi.cineguia.upload;

/** O arquivo enviado não é JPEG, PNG nem WebP (conferido pelos bytes). Vira 415. */
public class TipoDeArquivoInvalidoException extends RuntimeException {

	public TipoDeArquivoInvalidoException() {
		super("Use uma imagem JPG, PNG ou WebP.");
	}
}
