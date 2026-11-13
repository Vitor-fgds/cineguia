package br.com.djvi.cineguia.seed;

import br.com.djvi.cineguia.admin.AdministradorRepository;
import br.com.djvi.cineguia.avaliacao.Avaliacao;
import br.com.djvi.cineguia.avaliacao.AvaliacaoRepository;
import br.com.djvi.cineguia.classificacao.Classificacao;
import br.com.djvi.cineguia.classificacao.ClassificacaoRepository;
import br.com.djvi.cineguia.config.CineguiaProperties;
import br.com.djvi.cineguia.filme.Filme;
import br.com.djvi.cineguia.filme.FilmeRepository;
import br.com.djvi.cineguia.genero.Genero;
import br.com.djvi.cineguia.genero.GeneroRepository;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Cria os filmes de demonstração (e as notas do administrador inicial) quando
 * {@code CINEGUIA_SEED_DEMO=true} e o catálogo está vazio. Roda depois do {@code AdminBootstrap}.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class SeedDemo implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(SeedDemo.class);
	private static final String ARQUIVO = "seed/filmes-demo.json";

	private final CineguiaProperties props;
	private final FilmeRepository filmes;
	private final GeneroRepository generos;
	private final ClassificacaoRepository classificacoes;
	private final AdministradorRepository administradores;
	private final AvaliacaoRepository avaliacoes;
	private final JsonMapper json;

	public SeedDemo(CineguiaProperties props, FilmeRepository filmes, GeneroRepository generos,
			ClassificacaoRepository classificacoes, AdministradorRepository administradores,
			AvaliacaoRepository avaliacoes, JsonMapper json) {
		this.props = props;
		this.filmes = filmes;
		this.generos = generos;
		this.classificacoes = classificacoes;
		this.administradores = administradores;
		this.avaliacoes = avaliacoes;
		this.json = json;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (!props.seedDemo() || filmes.count() > 0) {
			return;
		}
		var generoPorNome = generos.findAll().stream()
				.collect(Collectors.toMap(g -> chave(g.getNome()), Function.identity()));
		var classificacaoPorNome = classificacoes.findAll().stream()
				.collect(Collectors.toMap(c -> chave(c.getNome()), Function.identity()));
		var admin = administradores.findByEmailIgnoreCase(props.admin().email().strip()).orElse(null);
		if (admin == null) {
			log.warn("Administrador inicial não encontrado: filmes de demonstração sem notas.");
		}

		for (var item : ler()) {
			Classificacao classificacao = classificacaoPorNome.get(chave(item.classificacao()));
			if (classificacao == null) {
				throw new IllegalStateException("Classificação desconhecida no seed: " + item.classificacao());
			}
			var filme = new Filme(item.titulo(), item.sinopse(), item.imagemUrl(), item.linkStreaming(),
					item.anoLancamento().shortValue(), classificacao);
			filme.setPlataforma(item.plataforma());
			if (item.duracaoMin() != null) {
				filme.setDuracaoMin(item.duracaoMin().shortValue());
			}
			for (var nome : item.generos()) {
				Genero genero = generoPorNome.get(chave(nome));
				if (genero == null) {
					throw new IllegalStateException("Gênero desconhecido no seed: " + nome);
				}
				filme.getGeneros().add(genero);
			}
			filmes.save(filme);
			if (admin != null && item.nota() != null) {
				avaliacoes.save(new Avaliacao(filme, admin, item.nota()));
			}
		}
		log.info("Filmes de demonstração criados: {}", filmes.count());
	}

	private List<FilmeSeed> ler() {
		try (var entrada = new ClassPathResource(ARQUIVO).getInputStream()) {
			return List.of(json.readValue(entrada, FilmeSeed[].class));
		} catch (IOException e) {
			throw new UncheckedIOException("Não foi possível ler " + ARQUIVO, e);
		}
	}

	private static String chave(String nome) {
		return nome.strip().toLowerCase(Locale.ROOT);
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record FilmeSeed(String titulo, String sinopse, String imagemUrl, String linkStreaming, String plataforma,
			Integer anoLancamento, Integer duracaoMin, String classificacao, List<String> generos,
			BigDecimal nota) {
	}
}
