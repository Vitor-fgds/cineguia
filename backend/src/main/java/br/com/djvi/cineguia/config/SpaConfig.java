package br.com.djvi.cineguia.config;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Serve o frontend empacotado em {@code classpath:/static/}. Rotas do React (sem extensão e fora
 * de /api, /uploads, /actuator e Swagger) recebem o {@code index.html}; o resto dá 404.
 * No modo dev (Vite) não existe {@code static/index.html} e nada muda.
 */
@Configuration
public class SpaConfig implements WebMvcConfigurer {

	private final CineguiaProperties props;

	public SpaConfig(CineguiaProperties props) {
		this.props = props;
	}

	private static final List<String> PREFIXOS_DO_SERVIDOR =
			List.of("api/", "uploads/", "actuator/", "v3/", "swagger-ui");

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// Capas enviadas (RF19): nome é um UUID que nunca muda de conteúdo, então o cache pode ser longo.
		registry.addResourceHandler("/uploads/**")
				.addResourceLocations(pastaDeUploads())
				.setCacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic().immutable());
		// Arquivos de /assets têm hash no nome (Vite): podem ficar em cache por um ano.
		registry.addResourceHandler("/assets/**")
				.addResourceLocations("classpath:/static/assets/")
				.setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());
		// index.html e rotas do React: o navegador revalida sempre e pega o deploy novo.
		registry.addResourceHandler("/**")
				.addResourceLocations("classpath:/static/")
				.setCacheControl(CacheControl.noCache())
				.resourceChain(true)
				.addResolver(new PathResourceResolver() {
					@Override
					protected Resource getResource(String caminho, Resource local) throws IOException {
						Resource pedido = local.createRelative(caminho);
						if (pedido.exists() && pedido.isReadable()) {
							return pedido;
						}
						if (ehRotaDoReact(caminho)) {
							Resource index = new ClassPathResource("static/index.html");
							return index.exists() ? index : null;
						}
						return null;
					}
				});
	}

	/** Termina em "/" mesmo que a pasta ainda não exista (Volume da Railway cobre /data no início). */
	private String pastaDeUploads() {
		String uri = Path.of(props.uploadDir()).toAbsolutePath().normalize().toUri().toString();
		return uri.endsWith("/") ? uri : uri + "/";
	}

	private static boolean ehRotaDoReact(String caminho) {
		if (PREFIXOS_DO_SERVIDOR.stream().anyMatch(caminho::startsWith)) {
			return false;
		}
		String ultimo = caminho.substring(caminho.lastIndexOf('/') + 1);
		return !ultimo.contains(".");
	}
}
