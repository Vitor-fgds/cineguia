package br.com.djvi.cineguia.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** CRUD de gêneros (RF17) e classificações (RF18): nome único e RN06. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class GeneroClassificacaoAdminIntegracaoTest extends AdminTestBase {

	// ---------- Gênero ----------

	@Test
	void criaGeneroComLocationEQtdZero() throws Exception {
		mvc.perform(admin.post("/api/admin/generos", "{\"nome\":\"  Policial \"}"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/generos/")))
				.andExpect(jsonPath("$.nome").value("Policial"))
				.andExpect(jsonPath("$.qtdFilmes").value(0));
	}

	@Test
	void nomeDeGeneroEmBrancoOuGrandeDemaisDa400() throws Exception {
		mvc.perform(admin.post("/api/admin/generos", "{\"nome\":\"   \"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.nome").value("Digite o nome do gênero."));
		mvc.perform(admin.post("/api/admin/generos", "{\"nome\":\"" + "x".repeat(61) + "\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.nome").exists());
	}

	@Test
	void nomeDeGeneroRepetidoDa409SemDiferenciarMaiusculasEAcentos() throws Exception {
		for (var nome : new String[] {"Drama", "DRAMA", "drama ", "Acao", "ficção CIENTIFICA"}) {
			mvc.perform(admin.post("/api/admin/generos", "{\"nome\":\"" + nome + "\"}"))
					.andExpect(status().isConflict())
					.andExpect(jsonPath("$.errors.nome").value("Já existe um gênero com esse nome."));
		}
		assertThat(generos.count()).isEqualTo(12);
	}

	@Test
	void renomearGenero() throws Exception {
		int id = criarGenero("Policial");

		mvc.perform(admin.put("/api/admin/generos/" + id, "{\"nome\":\"Drama\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.errors.nome").exists());

		// o próprio gênero não conta como duplicado: só a caixa muda
		mvc.perform(admin.put("/api/admin/generos/" + id, "{\"nome\":\"POLICIAL\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("POLICIAL"));

		mvc.perform(admin.put("/api/admin/generos/999999", "{\"nome\":\"Qualquer\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void generoComFilmesNaoSaiEMostraAQuantidade() throws Exception {
		long qtd = generos.contarFilmes(generoId("Drama"));
		assertThat(qtd).isEqualTo(5);

		mvc.perform(admin.delete("/api/admin/generos/{id}", generoId("Drama")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("O gênero Drama tem 5 filmes vinculados."))
				.andExpect(jsonPath("$.qtdFilmes").value(5));
		assertThat(generos.existsById(generoId("Drama"))).isTrue();
	}

	@Test
	void mensagemNoSingularComUmFilme() throws Exception {
		// Ação tem só Cidade de Deus no catálogo de demonstração
		assertThat(generos.contarFilmes(generoId("Ação"))).isEqualTo(1);
		mvc.perform(admin.delete("/api/admin/generos/{id}", generoId("Ação")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("O gênero Ação tem 1 filme vinculado."));
	}

	@Test
	void generoSemFilmesSaiEInexistenteDa404() throws Exception {
		int id = criarGenero("Policial");
		mvc.perform(admin.delete("/api/admin/generos/{id}", id)).andExpect(status().isNoContent());
		assertThat(generos.existsById(id)).isFalse();
		mvc.perform(admin.delete("/api/admin/generos/{id}", id))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Gênero não encontrado."));
		// Faroeste não tem filme e é dado de referência: continua intocado
		assertThat(generoId("Faroeste")).isNotNull();
	}

	// ---------- Classificação ----------

	@Test
	void criaClassificacaoEDescricaoEmBrancoViraNula() throws Exception {
		mvc.perform(admin.post("/api/admin/classificacoes", "{\"nome\":\"  20 anos \",\"descricao\":\"   \"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nome").value("20 anos"))
				.andExpect(jsonPath("$.descricao").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.qtdFilmes").value(0));
	}

	@Test
	void classificacaoInvalidaDa400() throws Exception {
		mvc.perform(admin.post("/api/admin/classificacoes", "{\"nome\":\"\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.nome").value("Digite o nome da classificação."));
		mvc.perform(admin.post("/api/admin/classificacoes",
						"{\"nome\":\"Ok\",\"descricao\":\"" + "d".repeat(121) + "\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.descricao").exists());
	}

	@Test
	void nomeDeClassificacaoRepetidoDa409() throws Exception {
		for (var nome : new String[] {"Livre", "LIVRE", " 16 ANOS"}) {
			mvc.perform(admin.post("/api/admin/classificacoes", "{\"nome\":\"" + nome + "\"}"))
					.andExpect(status().isConflict())
					.andExpect(jsonPath("$.errors.nome").value("Já existe uma classificação com esse nome."));
		}
		assertThat(classificacoes.count()).isEqualTo(6);
	}

	@Test
	void editarClassificacaoPermiteOProprioNomeComOutraCaixa() throws Exception {
		var corpo = mvc.perform(admin.post("/api/admin/classificacoes", "{\"nome\":\"20 anos\"}"))
				.andReturn().getResponse().getContentAsString();
		int id = JsonPath.read(corpo, "$.id");

		mvc.perform(admin.put("/api/admin/classificacoes/" + id, "{\"nome\":\"Livre\"}"))
				.andExpect(status().isConflict());
		mvc.perform(admin.put("/api/admin/classificacoes/" + id,
						"{\"nome\":\"20 ANOS\",\"descricao\":\"Só para adultos\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("20 ANOS"))
				.andExpect(jsonPath("$.descricao").value("Só para adultos"));
		mvc.perform(admin.put("/api/admin/classificacoes/999999", "{\"nome\":\"Qualquer\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void classificacaoComFilmesNaoSaiEMostraAQuantidade() throws Exception {
		long qtd = classificacoes.contarFilmes(classificacaoId("16 anos"));
		assertThat(qtd).isEqualTo(3);

		mvc.perform(admin.delete("/api/admin/classificacoes/{id}", classificacaoId("16 anos")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("A classificação 16 anos tem 3 filmes vinculados."))
				.andExpect(jsonPath("$.qtdFilmes").value(3));

		// com um único filme, a mensagem fica no singular
		assertThat(classificacoes.contarFilmes(classificacaoId("14 anos"))).isEqualTo(1);
		mvc.perform(admin.delete("/api/admin/classificacoes/{id}", classificacaoId("14 anos")))
				.andExpect(jsonPath("$.detail").value("A classificação 14 anos tem 1 filme vinculado."));
	}

	@Test
	void classificacaoSemFilmesSaiEInexistenteDa404() throws Exception {
		var corpo = mvc.perform(admin.post("/api/admin/classificacoes", "{\"nome\":\"20 anos\"}"))
				.andReturn().getResponse().getContentAsString();
		int id = JsonPath.read(corpo, "$.id");

		mvc.perform(admin.delete("/api/admin/classificacoes/{id}", id)).andExpect(status().isNoContent());
		mvc.perform(admin.delete("/api/admin/classificacoes/{id}", id))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Classificação não encontrada."));
	}

	private int criarGenero(String nome) throws Exception {
		var corpo = mvc.perform(admin.post("/api/admin/generos", "{\"nome\":\"" + nome + "\"}"))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.read(corpo, "$.id");
	}
}
