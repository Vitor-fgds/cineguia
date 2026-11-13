package br.com.djvi.cineguia.security;

import br.com.djvi.cineguia.common.error.MuitasTentativasException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Limite simples de falhas de login por IP + e-mail: {@value #MAXIMO} falhas por minuto, depois 429.
 * Fica em memória (uma instância da API); reiniciar a aplicação zera os contadores.
 */
@Component
public class LimiteTentativasLogin {

	static final int MAXIMO = 5;
	static final Duration JANELA = Duration.ofMinutes(1);

	private record Janela(int falhas, Instant inicio) {
	}

	private final ConcurrentHashMap<String, Janela> janelas = new ConcurrentHashMap<>();
	private final Clock relogio;

	public LimiteTentativasLogin() {
		this(Clock.systemUTC());
	}

	LimiteTentativasLogin(Clock relogio) {
		this.relogio = relogio;
	}

	/** Lança {@link MuitasTentativasException} se a chave já estourou o limite na janela atual. */
	public void verificar(String ip, String email) {
		var agora = relogio.instant();
		janelas.values().removeIf(j -> j.inicio().plus(JANELA).isBefore(agora));
		var janela = janelas.get(chave(ip, email));
		if (janela != null && janela.falhas() >= MAXIMO) {
			long restante = Duration.between(agora, janela.inicio().plus(JANELA)).toSeconds() + 1;
			throw new MuitasTentativasException(Math.max(restante, 1));
		}
	}

	public void registrarFalha(String ip, String email) {
		var agora = relogio.instant();
		janelas.merge(chave(ip, email), new Janela(1, agora),
				(atual, nova) -> new Janela(atual.falhas() + 1, atual.inicio()));
	}

	public void limpar(String ip, String email) {
		janelas.remove(chave(ip, email));
	}

	private static String chave(String ip, String email) {
		return ip + "|" + (email == null ? "" : email.strip().toLowerCase(Locale.ROOT));
	}
}
