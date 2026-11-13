package br.com.djvi.cineguia.security;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.djvi.cineguia.config.CineguiaProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class IpClienteTest {

	private static IpCliente com(String cabecalho) {
		return new IpCliente(new CineguiaProperties("x", null, false, true, null, "/tmp", cabecalho));
	}

	private static MockHttpServletRequest requisicao(String cabecalho, String valor) {
		var r = new MockHttpServletRequest();
		r.setRemoteAddr("10.0.0.1");
		if (cabecalho != null) {
			r.addHeader(cabecalho, valor);
		}
		return r;
	}

	@Test
	void semConfiguracaoIgnoraCabecalhosEUsaOIpDaConexao() {
		assertThat(com("").de(requisicao("X-Real-IP", "1.2.3.4"))).isEqualTo("10.0.0.1");
		assertThat(com(null).de(requisicao("X-Real-IP", "1.2.3.4"))).isEqualTo("10.0.0.1");
	}

	@Test
	void comConfiguracaoUsaOCabecalho() {
		assertThat(com("X-Real-IP").de(requisicao("X-Real-IP", "1.2.3.4"))).isEqualTo("1.2.3.4");
	}

	@Test
	void listaSeparadaPorVirgulaUsaOPrimeiro() {
		assertThat(com("X-Real-IP").de(requisicao("X-Real-IP", " 1.2.3.4 , 5.6.7.8"))).isEqualTo("1.2.3.4");
	}

	@Test
	void cabecalhoAusenteOuVazioCaiNoIpDaConexao() {
		assertThat(com("X-Real-IP").de(requisicao(null, null))).isEqualTo("10.0.0.1");
		assertThat(com("X-Real-IP").de(requisicao("X-Real-IP", " "))).isEqualTo("10.0.0.1");
	}
}
