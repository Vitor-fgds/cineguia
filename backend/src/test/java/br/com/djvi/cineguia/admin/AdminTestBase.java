package br.com.djvi.cineguia.admin;

import br.com.djvi.cineguia.classificacao.Classificacao;
import br.com.djvi.cineguia.classificacao.ClassificacaoRepository;
import br.com.djvi.cineguia.filme.Filme;
import br.com.djvi.cineguia.filme.FilmeRepository;
import br.com.djvi.cineguia.genero.Genero;
import br.com.djvi.cineguia.genero.GeneroRepository;
import br.com.djvi.cineguia.security.TokenService;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base dos testes de admin. Todos compartilham o mesmo banco com os 10 filmes de demonstração
 * (o {@code CatalogoIntegracaoTest} conta 10), então cada teste devolve o catálogo como achou:
 * o que ele criou é apagado no fim.
 */
abstract class AdminTestBase {

	@Autowired
	protected MockMvc mvc;

	@Autowired
	protected TokenService tokens;

	@Autowired
	protected AdministradorRepository administradores;

	@Autowired
	protected FilmeRepository filmes;

	@Autowired
	protected GeneroRepository generos;

	@Autowired
	protected ClassificacaoRepository classificacoes;

	protected SessaoAdmin admin;

	private Set<Integer> filmesAntes;
	private Set<Integer> generosAntes;
	private Set<Integer> classificacoesAntes;

	@BeforeEach
	void abrirSessao() throws Exception {
		admin = new SessaoAdmin(mvc, tokens, administradores);
		filmesAntes = filmes.findAll().stream().map(Filme::getId).collect(java.util.stream.Collectors.toSet());
		generosAntes = generos.findAll().stream().map(Genero::getId).collect(java.util.stream.Collectors.toSet());
		classificacoesAntes = classificacoes.findAll().stream().map(Classificacao::getId)
				.collect(java.util.stream.Collectors.toSet());
	}

	@AfterEach
	void restaurarCatalogo() {
		filmes.findAll().stream().filter(f -> !filmesAntes.contains(f.getId())).forEach(filmes::delete);
		filmes.flush();
		generos.findAll().stream().filter(g -> !generosAntes.contains(g.getId())).forEach(generos::delete);
		classificacoes.findAll().stream().filter(c -> !classificacoesAntes.contains(c.getId()))
				.forEach(classificacoes::delete);
	}

	protected Integer generoId(String nome) {
		return generos.findAll().stream().filter(g -> g.getNome().equals(nome)).findFirst().orElseThrow().getId();
	}

	protected Integer classificacaoId(String nome) {
		return classificacoes.findAll().stream().filter(c -> c.getNome().equals(nome)).findFirst().orElseThrow()
				.getId();
	}

	/** JSON de um filme válido; os testes trocam só o campo que querem estragar. */
	protected String filmeJson(String titulo, int ano) {
		return filmeJson(titulo, ano, "https://exemplo.com/capa.jpg", "https://plataforma.com/filme",
				"[%d]".formatted(generoId("Drama")), classificacaoId("Livre"));
	}

	protected String filmeJson(String titulo, int ano, String imagemUrl, String link, String generoIds,
			Integer classificacaoId) {
		return """
				{"titulo":%s,"anoLancamento":%d,"duracaoMin":120,"sinopse":"Uma sinopse.","imagemUrl":%s,\
				"linkStreaming":%s,"plataforma":"Plataforma","generoIds":%s,"classificacaoId":%s}"""
				.formatted(str(titulo), ano, str(imagemUrl), str(link), generoIds, classificacaoId);
	}

	protected static String str(String valor) {
		return valor == null ? "null" : "\"" + valor.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
	}
}
