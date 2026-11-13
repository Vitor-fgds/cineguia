package br.com.djvi.cineguia.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Segurança provisória da Fase 2. A Fase 3 apaga esta classe e coloca login, JWT e CSRF.
 * <ul>
 *   <li>dev: tudo liberado, para testar sem login;</li>
 *   <li>demais perfis: só {@code /actuator/health}; o resto é negado.</li>
 * </ul>
 */
@Configuration
public class SegurancaProvisoriaConfig {

	@Bean
	@Profile("dev")
	SecurityFilterChain liberadoNoDev(HttpSecurity http) {
		return http
				.csrf(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(a -> a.anyRequest().permitAll())
				.build();
	}

	@Bean
	@Profile("!dev")
	SecurityFilterChain somenteSaude(HttpSecurity http) {
		return http
				.csrf(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(a -> a
						.requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
						.anyRequest().denyAll())
				.build();
	}

	/** Sem usuários: impede o Spring de criar o usuário "user" com senha gerada no log. */
	@Bean
	UserDetailsService semUsuarios() {
		return new InMemoryUserDetailsManager();
	}
}
