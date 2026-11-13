package br.com.djvi.cineguia.security;

import br.com.djvi.cineguia.config.CineguiaProperties;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * IP de quem fez a requisição, usado no limite de tentativas de login. Atrás de proxy, o IP da
 * conexão é o do proxy; {@code CLIENT_IP_HEADER} (Railway: {@code X-Real-IP}) diz qual cabeçalho
 * confiar. Vazio, vale o IP da conexão: um cabeçalho que o visitante pode forjar não é lido.
 */
@Component
public class IpCliente {

	private final String cabecalho;

	public IpCliente(CineguiaProperties props) {
		this.cabecalho = props.clientIpHeader() == null ? "" : props.clientIpHeader().strip();
	}

	public String de(HttpServletRequest request) {
		if (!cabecalho.isEmpty()) {
			var valor = request.getHeader(cabecalho);
			if (valor != null) {
				var primeiro = valor.split(",")[0].strip();
				if (!primeiro.isEmpty()) {
					return primeiro;
				}
			}
		}
		return request.getRemoteAddr();
	}
}
