package br.com.djvi.cineguia.security;

import br.com.djvi.cineguia.config.CineguiaProperties;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.Cookie;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Segurança da API: JWT em cookie HttpOnly (resource server), CSRF para SPA, cabeçalhos,
 * CSP e CORS opcional. Sem sessão no servidor.
 */
@Configuration
public class SegurancaConfig {

	private static final String CSP = "default-src 'self'; img-src 'self' https: data:; "
			+ "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; "
			+ "font-src https://fonts.gstatic.com; script-src 'self'; frame-ancestors 'none'; "
			+ "base-uri 'self'; form-action 'self'";

	@Bean
	SecurityFilterChain filtros(HttpSecurity http, RespostaProblemaSeguranca problemas,
			UrlBasedCorsConfigurationSource cors, TokenService tokens, CookieSessao cookies) throws Exception {
		return http
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				.csrf(c -> c.spa())
				.cors(c -> c.configurationSource(cors))
				.headers(h -> h
						.contentSecurityPolicy(csp -> csp.policyDirectives(CSP))
						.referrerPolicy(r -> r.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
						.frameOptions(f -> f.deny())
						// Só é enviado em requisição HTTPS (o proxy da Railway manda X-Forwarded-Proto).
						.httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31_536_000)))
				.authorizeHttpRequests(a -> a
						.dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
						.requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/logout").permitAll()
						.requestMatchers("/api/auth/me", "/api/admin/**").authenticated()
						.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
						.requestMatchers(HttpMethod.GET, "/**").permitAll()
						.requestMatchers(HttpMethod.HEAD, "/**").permitAll()
						.anyRequest().denyAll())
				.oauth2ResourceServer(o -> o
						.bearerTokenResolver(resolvedorDeCookie())
						.authenticationEntryPoint(problemas)
						.accessDeniedHandler(problemas)
						.jwt(Customizer.withDefaults()))
				// O resource server isenta de CSRF toda requisição em que o resolvedor acha um token, e aqui o
				// token vem do cookie: sem esta segunda verificação, um POST só com o cookie passaria.
				.addFilterBefore(csrfObrigatorio(problemas), BearerTokenAuthenticationFilter.class)
				// RN09: depois da autenticação pelo JWT, renova o cookie de quem está usando a sessão.
				.addFilterAfter(new RenovacaoSessaoFilter(tokens, cookies), BearerTokenAuthenticationFilter.class)
				.exceptionHandling(e -> e
						.authenticationEntryPoint(problemas)
						.accessDeniedHandler(problemas))
				.build();
	}

	/** Exige o header X-XSRF-TOKEN igual ao cookie XSRF-TOKEN em todo método que altera dados. */
	private static CsrfFilter csrfObrigatorio(RespostaProblemaSeguranca problemas) {
		var filtro = new CsrfFilter(CookieCsrfTokenRepository.withHttpOnlyFalse());
		filtro.setRequestHandler(new CsrfTokenRequestAttributeHandler());
		filtro.setAccessDeniedHandler(problemas);
		return filtro;
	}

	/** O JWT vem do cookie CG_SESSAO. No login o cookie velho é ignorado, para não atrapalhar. */
	private static BearerTokenResolver resolvedorDeCookie() {
		return request -> {
			if (HttpMethod.POST.matches(request.getMethod()) && "/api/auth/login".equals(request.getRequestURI())) {
				return null;
			}
			var recebidos = request.getCookies();
			if (recebidos == null) {
				return null;
			}
			for (Cookie c : recebidos) {
				if (CookieSessao.NOME.equals(c.getName()) && !c.getValue().isBlank()) {
					return c.getValue();
				}
			}
			return null;
		};
	}

	/** CORS desligado por padrão (mesma origem). {@code APP_CORS_ORIGINS} libera um frontend à parte. */
	@Bean
	UrlBasedCorsConfigurationSource corsConfigurationSource(CineguiaProperties props) {
		var fonte = new UrlBasedCorsConfigurationSource();
		List<String> origens = props.corsOrigins() == null ? List.of()
				: props.corsOrigins().stream().map(String::strip).filter(o -> !o.isEmpty()).toList();
		if (!origens.isEmpty()) {
			var config = new CorsConfiguration();
			config.setAllowedOrigins(origens);
			config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
			config.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
			config.setAllowCredentials(true);
			config.setMaxAge(3600L);
			fonte.registerCorsConfiguration("/api/**", config);
		}
		return fonte;
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	AuthenticationManager authenticationManager(UserDetailsService usuarios, PasswordEncoder encoder) {
		var provider = new DaoAuthenticationProvider(usuarios);
		provider.setPasswordEncoder(encoder);
		return new ProviderManager(provider);
	}
}
