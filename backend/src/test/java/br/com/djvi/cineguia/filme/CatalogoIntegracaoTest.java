package br.com.djvi.cineguia.filme;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import br.com.djvi.cineguia.classificacao.ClassificacaoRepository;
import br.com.djvi.cineguia.genero.GeneroRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** API pública do catálogo sobre os 10 filmes do SeedDemo (RF01–RF04, RF07, RF08). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class CatalogoIntegracaoTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	FilmeRepository filmes;

	@Autowired
	GeneroRepository generos;

	@Autowired
	ClassificacaoRepository classificacoes;

	@Test
	void listaTodosOrdenadosPorTituloComOFormatoDoResumo() throws Exception {
		mvc.perform(get("/api/filmes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalItens").value(10))
				.andExpect(jsonPath("$.itens[0].titulo").value("A Viagem de Chihiro"))
				.andExpect(jsonPath("$.itens[0].anoLancamento").value(2001))
				.andExpect(jsonPath("$.itens[0].imagemUrl").isNotEmpty())
				.andExpect(jsonPath("$.itens[0].classificacao.nome").value("Livre"))
				.andExpect(jsonPath("$.itens[0].generos[*].nome").value(contains("Animação", "Aventura")))
				.andExpect(jsonPath("$.itens[0].sinopse").doesNotExist())
				.andExpect(jsonPath("$.itens[0].linkStreaming").doesNotExist());
	}

	@Test
	void buscaPorTituloIgnoraMaiusculasEContem() throws Exception {
		mvc.perform(get("/api/filmes").param("q", "cidade"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", hasSize(1)))
				.andExpect(jsonPath("$.itens[0].titulo").value("Cidade de Deus"));
	}

	@Test
	void buscaIgnoraAcentosNosDoisLados() throws Exception {
		mvc.perform(get("/api/filmes").param("q", "compadecida"))
				.andExpect(jsonPath("$.itens", hasSize(1)))
				.andExpect(jsonPath("$.itens[0].titulo").value("O Auto da Compadecida"));
		mvc.perform(get("/api/filmes").param("q", "COMPADECÍDA"))
				.andExpect(jsonPath("$.itens", hasSize(1)));
		mvc.perform(get("/api/filmes").param("q", "ainda estou aqui"))
				.andExpect(jsonPath("$.itens[0].titulo").value("Ainda Estou Aqui"));
	}

	@Test
	void buscaSemResultadoOuComCuringaDevolveListaVazia() throws Exception {
		mvc.perform(get("/api/filmes").param("q", "acao"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", empty()));
		mvc.perform(get("/api/filmes").param("q", "%"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", empty()));
		mvc.perform(get("/api/filmes").param("q", "_"))
				.andExpect(jsonPath("$.itens", empty()));
		mvc.perform(get("/api/filmes").param("q", "\\"))
				.andExpect(jsonPath("$.itens", empty()));
	}

	@Test
	void buscaEmBrancoEquivaleASemFiltro() throws Exception {
		mvc.perform(get("/api/filmes").param("q", "   "))
				.andExpect(jsonPath("$.totalItens").value(10));
	}

	@Test
	void filtraPorGenero() throws Exception {
		var drama = generos.findAll().stream().filter(g -> g.getNome().equals("Drama")).findFirst().orElseThrow();
		mvc.perform(get("/api/filmes").param("genero", drama.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", not(empty())))
				.andExpect(jsonPath("$.itens[*].generos[*].nome", hasItem("Drama")))
				.andExpect(jsonPath("$.itens[*].titulo", hasItem("Cidade de Deus")));
	}

	@Test
	void filtraPorClassificacao() throws Exception {
		var c16 = classificacoes.findAll().stream().filter(c -> c.getNome().equals("16 anos"))
				.findFirst().orElseThrow();
		mvc.perform(get("/api/filmes").param("classificacao", c16.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", not(empty())))
				.andExpect(jsonPath("$.itens[*].classificacao.nome", everyItem(org.hamcrest.Matchers.is("16 anos"))));
	}

	@Test
	void filtrosCombinamPorE() throws Exception {
		var drama = generoId("Drama");
		var c16 = classificacaoId("16 anos");
		var livre = classificacaoId("Livre");

		// Drama (5 filmes) e 16 anos (3 filmes) juntos: só Cidade de Deus e Parasita.
		mvc.perform(get("/api/filmes").param("genero", drama.toString()).param("classificacao", c16.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalItens").value(2))
				.andExpect(jsonPath("$.itens[*].titulo").value(contains("Cidade de Deus", "Parasita")));

		// Os três filtros juntos.
		mvc.perform(get("/api/filmes").param("q", "CIDADE").param("genero", drama.toString())
				.param("classificacao", c16.toString()))
				.andExpect(jsonPath("$.itens[*].titulo").value(contains("Cidade de Deus")));

		// Busca + classificação, sem acento.
		mvc.perform(get("/api/filmes").param("q", "compadecida").param("classificacao", livre.toString()))
				.andExpect(jsonPath("$.itens[*].titulo").value(contains("O Auto da Compadecida")));

		// Gênero + classificação sem filme em comum, e busca que não casa com o gênero.
		mvc.perform(get("/api/filmes").param("genero", generoId("Terror").toString())
				.param("classificacao", livre.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", empty()))
				.andExpect(jsonPath("$.totalItens").value(0))
				.andExpect(jsonPath("$.totalPaginas").value(0));
		mvc.perform(get("/api/filmes").param("q", "cidade").param("genero", generoId("Animação").toString()))
				.andExpect(jsonPath("$.itens", empty()));
	}

	@Test
	void filtroEmBrancoOuInexistenteNaoQuebra() throws Exception {
		mvc.perform(get("/api/filmes").param("q", "").param("genero", "999999"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", empty()));
		mvc.perform(get("/api/filmes").param("genero", "abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("O parâmetro 'genero' é inválido."));
	}

	@Test
	void ordenaPorTituloPorPadrao() throws Exception {
		mvc.perform(get("/api/filmes").param("ordem", "titulo"))
				.andExpect(jsonPath("$.itens[0].titulo").value("A Viagem de Chihiro"));
	}

	@Test
	void ordenaPorNotaDecrescenteComDesempatePorTitulo() throws Exception {
		// 8,7 Interestelar; 8,6 empatados (Chihiro, Cidade de Deus, Compadecida); depois 8,5 (Casablanca, Parasita).
		mvc.perform(get("/api/filmes").param("ordem", "nota"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].titulo").value("Interestelar"))
				.andExpect(jsonPath("$.itens[0].nota").value(8.7))
				.andExpect(jsonPath("$.itens[1].titulo").value("A Viagem de Chihiro"))
				.andExpect(jsonPath("$.itens[2].titulo").value("Cidade de Deus"))
				.andExpect(jsonPath("$.itens[3].titulo").value("O Auto da Compadecida"))
				.andExpect(jsonPath("$.itens[4].titulo").value("Casablanca"))
				.andExpect(jsonPath("$.itens[5].titulo").value("Parasita"));
	}

	@Test
	void ordenaPorAnoDoMaisRecenteParaOMaisAntigo() throws Exception {
		mvc.perform(get("/api/filmes").param("ordem", "ano").param("tamanho", "50"))
				.andExpect(jsonPath("$.itens[0].titulo").value("Ainda Estou Aqui"))
				.andExpect(jsonPath("$.itens[9].titulo").value("Casablanca"));
	}

	@Test
	void ordemDesconhecidaDa400() throws Exception {
		mvc.perform(get("/api/filmes").param("ordem", "xyz"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("O parâmetro 'ordem' é inválido."));
	}

	@Test
	void paginaDe8PorPadraoEResumoTrazNota() throws Exception {
		mvc.perform(get("/api/filmes"))
				.andExpect(jsonPath("$.itens", hasSize(8)))
				.andExpect(jsonPath("$.pagina").value(0))
				.andExpect(jsonPath("$.tamanho").value(8))
				.andExpect(jsonPath("$.totalItens").value(10))
				.andExpect(jsonPath("$.totalPaginas").value(2))
				.andExpect(jsonPath("$.itens[0].nota").isNumber());
		mvc.perform(get("/api/filmes").param("pagina", "1"))
				.andExpect(jsonPath("$.itens", hasSize(2)))
				.andExpect(jsonPath("$.pagina").value(1));
	}

	@Test
	void paginaAlemDoFimDevolveListaVaziaComOsTotais() throws Exception {
		mvc.perform(get("/api/filmes").param("pagina", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", empty()))
				.andExpect(jsonPath("$.pagina").value(5))
				.andExpect(jsonPath("$.totalItens").value(10))
				.andExpect(jsonPath("$.totalPaginas").value(2));
	}

	@Test
	void tamanhoTemMaximoDe50() throws Exception {
		mvc.perform(get("/api/filmes").param("tamanho", "500"))
				.andExpect(jsonPath("$.tamanho").value(50))
				.andExpect(jsonPath("$.itens", hasSize(10)));
		mvc.perform(get("/api/filmes").param("tamanho", "3").param("pagina", "3"))
				.andExpect(jsonPath("$.itens", hasSize(1)))
				.andExpect(jsonPath("$.totalPaginas").value(4));
	}

	@Test
	void detalheTemSinopseELinkDeStreaming() throws Exception {
		var id = idDo("Cidade de Deus");
		mvc.perform(get("/api/filmes/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.titulo").value("Cidade de Deus"))
				.andExpect(jsonPath("$.sinopse").isNotEmpty())
				.andExpect(jsonPath("$.linkStreaming").value(org.hamcrest.Matchers.startsWith("http")))
				.andExpect(jsonPath("$.duracaoMin").value(notNullValue()))
				.andExpect(jsonPath("$.classificacao.id").isNumber())
				.andExpect(jsonPath("$.generos", not(empty())))
				.andExpect(jsonPath("$.nota").value(8.6));
	}

	@Test
	void filmeInexistenteDevolve404() throws Exception {
		mvc.perform(get("/api/filmes/{id}", 999999))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Filme não encontrado."));
		mvc.perform(get("/api/filmes/{id}/relacionados", 999999))
				.andExpect(status().isNotFound());
	}

	@Test
	void relacionadosDividemGeneroComOFilmeEFicamNoLimite() throws Exception {
		var id = idDo("Interestelar");
		var corpo = mvc.perform(get("/api/filmes/{id}", id)).andReturn().getResponse().getContentAsString();
		var generosDoFilme = com.jayway.jsonpath.JsonPath.<java.util.List<String>>read(corpo, "$.generos[*].nome");

		mvc.perform(get("/api/filmes/{id}/relacionados", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(lessThanOrEqualTo(4))))
				.andExpect(jsonPath("$", not(empty())))
				.andExpect(jsonPath("$[*].id", not(hasItem(id))))
				.andExpect(jsonPath("$[*].generos[*].nome", hasItem(org.hamcrest.Matchers.in(generosDoFilme))));

		mvc.perform(get("/api/filmes/{id}/relacionados", id).param("limite", "1"))
				.andExpect(jsonPath("$", hasSize(1)));
	}

	@Test
	void generosVemComQuantidadeDeFilmesIgualAoFiltro() throws Exception {
		var drama = generos.findAll().stream().filter(g -> g.getNome().equals("Drama")).findFirst().orElseThrow();
		long esperado = filmes.count(FilmeSpecs.temGenero(drama.getId()));

		mvc.perform(get("/api/generos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(12)))
				.andExpect(jsonPath("$[?(@.nome=='Drama')].qtdFilmes").value(contains((int) esperado)))
				.andExpect(jsonPath("$[?(@.nome=='Faroeste')].qtdFilmes").value(contains(0)));

		mvc.perform(get("/api/generos/{id}", drama.getId()))
				.andExpect(jsonPath("$.nome").value("Drama"))
				.andExpect(jsonPath("$.qtdFilmes").value((int) esperado));
		mvc.perform(get("/api/generos/{id}", 999999))
				.andExpect(status().isNotFound());
	}

	@Test
	void classificacoesVemComQuantidadeDeFilmes() throws Exception {
		var livre = classificacoes.findAll().stream().filter(c -> c.getNome().equals("Livre")).findFirst().orElseThrow();
		long esperado = filmes.count(FilmeSpecs.daClassificacao(livre.getId()));

		mvc.perform(get("/api/classificacoes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(6)))
				.andExpect(jsonPath("$[0].nome").value("Livre"))
				.andExpect(jsonPath("$[0].descricao").isNotEmpty())
				.andExpect(jsonPath("$[0].qtdFilmes").value((int) esperado));
	}

	private Integer generoId(String nome) {
		return generos.findAll().stream().filter(g -> g.getNome().equals(nome)).findFirst().orElseThrow().getId();
	}

	private Integer classificacaoId(String nome) {
		return classificacoes.findAll().stream().filter(c -> c.getNome().equals(nome)).findFirst().orElseThrow()
				.getId();
	}

	private Integer idDo(String titulo) {
		return filmes.findAll().stream().filter(f -> f.getTitulo().equals(titulo))
				.findFirst().orElseThrow().getId();
	}
}
