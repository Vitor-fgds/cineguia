package br.com.djvi.cineguia.upload;

import br.com.djvi.cineguia.common.error.RequisicaoInvalidaException;
import br.com.djvi.cineguia.config.CineguiaProperties;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Grava capas enviadas (RF19). O tipo vem dos bytes iniciais, nunca do nome nem do
 * Content-Type informado pelo cliente; o nome gravado é um UUID com a extensão do tipo detectado.
 */
@Service
public class CapaService {

	private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

	private final Path pasta;

	public CapaService(CineguiaProperties props) {
		this.pasta = Path.of(props.uploadDir()).toAbsolutePath().normalize();
	}

	public CapaResponse salvar(MultipartFile arquivo) {
		if (arquivo == null || arquivo.isEmpty()) {
			throw new RequisicaoInvalidaException("Escolha uma imagem para enviar.");
		}
		try {
			String extensao = detectarExtensao(arquivo);
			Files.createDirectories(pasta);
			String nome = UUID.randomUUID() + "." + extensao;
			try (InputStream in = arquivo.getInputStream()) {
				Files.copy(in, pasta.resolve(nome), StandardCopyOption.REPLACE_EXISTING);
			}
			return new CapaResponse("/uploads/" + nome);
		} catch (IOException e) {
			throw new UncheckedIOException("Falha ao gravar a capa", e);
		}
	}

	private static String detectarExtensao(MultipartFile arquivo) throws IOException {
		byte[] c = new byte[12];
		int lidos;
		try (InputStream in = arquivo.getInputStream()) {
			lidos = in.readNBytes(c, 0, c.length);
		}
		if (lidos >= 3 && (c[0] & 0xFF) == 0xFF && (c[1] & 0xFF) == 0xD8 && (c[2] & 0xFF) == 0xFF) {
			return "jpg";
		}
		if (lidos >= 8 && java.util.Arrays.equals(c, 0, 8, PNG, 0, 8)) {
			return "png";
		}
		if (lidos >= 12 && c[0] == 'R' && c[1] == 'I' && c[2] == 'F' && c[3] == 'F'
				&& c[8] == 'W' && c[9] == 'E' && c[10] == 'B' && c[11] == 'P') {
			return "webp";
		}
		throw new TipoDeArquivoInvalidoException();
	}
}
