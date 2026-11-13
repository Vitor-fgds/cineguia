package br.com.djvi.cineguia.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** CRUD de filmes (RF13, RF15, RF16) e as regras RN02 a RN05. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class FilmeAdminIntegracaoTest extends AdminTestBase {

	private static final String INVALIDO = "Há campos inválidos. Corrija e tente de novo.";

	// ---------- RN02 ----------

	@Test
	void semGeneroOuSemClassificacaoDa400ComMensagens() throws Exception {
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme A", 2020,
						"https://exemplo.com/a.jpg", "https://plataforma.com/a", "[]", classificacaoId("Livre"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value(INVALIDO))
				.andExpect(jsonPath("$.errors.generoIds").value("Escolha ao menos um gênero."));

		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme A", 2020,
						"https://exemplo.com/a.jpg", "https://plataforma.com/a", "null", classificacaoId("Livre"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.generoIds").value("Escolha ao menos um gênero."));

		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme A", 2020,
						"https://exemplo.com/a.jpg", "https://plataforma.com/a",
						"[%d]".formatted(generoId("Drama")), null)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.classificacaoId").value("Escolha uma classificação."));
	}

	@Test
	void generoOuClassificacaoInexistenteDa400NoCampo() throws Exception {
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme A", 2020,
						"https://exemplo.com/a.jpg", "https://plataforma.com/a",
						"[%d, 999999]".formatted(generoId("Drama")), classificacaoId("Livre"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.generoIds").value("Gênero não encontrado."));

		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme A", 2020,
						"https://exemplo.com/a.jpg", "https://plataforma.com/a",
						"[%d]".formatted(generoId("Drama")), 999999)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.classificacaoId").value("Classificação não encontrada."));
	}

	// ---------- RN03 ----------

	@Test
	void tituloSinopseCapaELinkEmBrancoDao400() throws Exception {
		var json = """
				{"titulo":"   ","anoLancamento":2020,"sinopse":" ","imagemUrl":"","linkStreaming":"",\
				"generoIds":[%d],"classificacaoId":%d}""".formatted(generoId("Drama"), classificacaoId("Livre"));
		mvc.perform(admin.post("/api/admin/filmes", json))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.titulo").value("Informe o título do filme."))
				.andExpect(jsonPath("$.errors.sinopse").value("Escreva a sinopse."))
				.andExpect(jsonPath("$.errors.imagemUrl").exists())
				.andExpect(jsonPath("$.errors.linkStreaming").exists());
		assertThat(filmes.count()).isEqualTo(10);
	}

	@Test
	void anoForaDoLimiteEDuracaoInvalidaDao400() throws Exception {
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme A", 1700)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.anoLancamento").value("Use um ano entre 1888 e 2100."));
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme A", 2020).replace("\"duracaoMin\":120", "\"duracaoMin\":0")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.duracaoMin").value("Use um número de minutos entre 1 e 1000."));
	}

	// ---------- RN04 ----------

	@ParameterizedTest
	@ValueSource(strings = {"javascript:alert(1)", "ftp://plataforma.com/x", "https://semponto", "plataforma.com/x",
			"https://com espaco.com/x"})
	void linkQueNaoEHttpDa400(String link) throws Exception {
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme A", 2020,
						"https://exemplo.com/a.jpg", link, "[%d]".formatted(generoId("Drama")), classificacaoId("Livre"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.linkStreaming").value(
						"O link deve começar com http:// ou https://, como https://plataforma.com/filme."));
	}

	@ParameterizedTest
	@ValueSource(strings = {"http://exemplo.com/a.jpg", "//evil.com/a.jpg", "/etc/passwd", "/capas/../a.jpg",
			"javascript:alert(1)", "data:image/png;base64,AAAA"})
	void capaForaDoPermitidoDa400(String capa) throws Exception {
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme A", 2020,
						capa, "https://plataforma.com/a", "[%d]".formatted(generoId("Drama")), classificacaoId("Livre"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.imagemUrl").exists());
	}

	@ParameterizedTest
	@ValueSource(strings = {"https://exemplo.com/a.jpg", "/capas/a.jpg", "/uploads/a.webp"})
	void capaPermitidaCria(String capa) throws Exception {
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme Capa " + capa.hashCode(), 2020,
						capa, "HTTP://Plataforma.com/a", "[%d]".formatted(generoId("Drama")), classificacaoId("Livre"))))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.imagemUrl").value(capa));
	}

	// ---------- RN05 ----------

	@Test
	void tituloEAnoRepetidosDao409SemDiferenciarMaiusculasEAcentos() throws Exception {
		for (var titulo : new String[] {"Interestelar", "interestelar", "ÍNTERESTELAR ", "  INTERESTELAR"}) {
			mvc.perform(admin.post("/api/admin/filmes", filmeJson(titulo, 2014)))
					.andExpect(status().isConflict())
					.andExpect(jsonPath("$.errors.titulo")
							.value("Já existe um filme com este título e o ano 2014 no catálogo."));
		}
		assertThat(filmes.count()).isEqualTo(10);
	}

	@Test
	void mesmoTituloEmOutroAnoPode() throws Exception {
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Interestelar", 2015)))
				.andExpect(status().isCreated());
	}

	@Test
	void editarParaTituloEAnoDeOutroFilmeDa409MasComOProprioPassa() throws Exception {
		var id = criar("Filme Editavel", 2021);

		mvc.perform(admin.put("/api/admin/filmes/" + id, filmeJson("interestelar", 2014)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.errors.titulo").exists());

		mvc.perform(admin.put("/api/admin/filmes/" + id, filmeJson("FILME EDITAVEL", 2021)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.titulo").value("FILME EDITAVEL"));
	}

	// ---------- Fluxo completo ----------

	@Test
	void criarLerEditarExcluir() throws Exception {
		var resposta = mvc.perform(admin.post("/api/admin/filmes", filmeJson("  Filme Fluxo  ", 2022)))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", containsString("/api/admin/filmes/")))
				.andExpect(jsonPath("$.titulo").value("Filme Fluxo"))
				.andReturn().getResponse().getContentAsString();
		int id = JsonPath.read(resposta, "$.id");

		mvc.perform(admin.get("/api/admin/filmes/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.classificacaoId").value(classificacaoId("Livre")))
				.andExpect(jsonPath("$.generoIds", hasSize(1)))
				.andExpect(jsonPath("$.generoIds[0]").value(generoId("Drama")))
				.andExpect(jsonPath("$.plataforma").value("Plataforma"))
				.andExpect(jsonPath("$.criadoEm").exists());

		var antes = filmes.findById(id).orElseThrow().getAtualizadoEm();
		// edição idêntica: atualizadoEm precisa avançar mesmo assim
		mvc.perform(admin.put("/api/admin/filmes/" + id, filmeJson("Filme Fluxo", 2022)))
				.andExpect(status().isOk());
		var depois = filmes.findById(id).orElseThrow().getAtualizadoEm();
		assertThat(depois).isAfter(antes);

		var trocado = filmeJson("Filme Fluxo 2", 2023, "/uploads/novo.webp", "https://plataforma.com/novo",
				"[%d, %d]".formatted(generoId("Ação"), generoId("Aventura")), classificacaoId("12 anos"));
		mvc.perform(admin.put("/api/admin/filmes/" + id, trocado))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.titulo").value("Filme Fluxo 2"))
				.andExpect(jsonPath("$.generoIds", hasSize(2)))
				.andExpect(jsonPath("$.classificacaoId").value(classificacaoId("12 anos")));

		mvc.perform(admin.delete("/api/admin/filmes/{id}", id)).andExpect(status().isNoContent());
		mvc.perform(admin.get("/api/admin/filmes/{id}", id))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Filme não encontrado."));
	}

	@Test
	void filmeInexistenteDa404EmLeituraEdicaoEExclusao() throws Exception {
		mvc.perform(admin.get("/api/admin/filmes/{id}", 999999)).andExpect(status().isNotFound());
		mvc.perform(admin.put("/api/admin/filmes/999999", filmeJson("Filme A", 2020))).andExpect(status().isNotFound());
		mvc.perform(admin.delete("/api/admin/filmes/{id}", 999999)).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail", is("Filme não encontrado.")));
	}

	private int criar(String titulo, int ano) throws Exception {
		var corpo = mvc.perform(admin.post("/api/admin/filmes", filmeJson(titulo, ano)))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.read(corpo, "$.id");
	}
}
