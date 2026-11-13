package br.com.djvi.cineguia.admin;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import br.com.djvi.cineguia.avaliacao.AvaliacaoRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Avaliação do administrador e nota média (RF20). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class AvaliacaoIntegracaoTest extends AdminTestBase {

	@Autowired
	AvaliacaoRepository avaliacoes;

	private Administrador segundo;

	@AfterEach
	void apagarSegundoAdmin() {
		if (segundo != null) {
			administradores.delete(segundo); // as avaliações dele saem junto (ON DELETE CASCADE)
		}
	}

	@Test
	void notaDaCriacaoViraMinhaNotaEANotaPublica() throws Exception {
		int id = criar("Filme Avaliado", 2020, "7.0");

		mvc.perform(admin.get("/api/admin/filmes/{id}", id))
				.andExpect(jsonPath("$.minhaNota").value(7.0));
		mvc.perform(get("/api/filmes/{id}", id))
				.andExpect(jsonPath("$.nota").value(7.0));
	}

	@Test
	void editarComNovaNotaFazUpsertSemDuplicarAvaliacao() throws Exception {
		int id = criar("Filme Upsert", 2020, "7.0");
		long antes = avaliacoes.count();

		mvc.perform(admin.put("/api/admin/filmes/" + id, comNota(filmeJson("Filme Upsert", 2020), "9.5")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.minhaNota").value(9.5));

		org.assertj.core.api.Assertions.assertThat(avaliacoes.count()).isEqualTo(antes);
		mvc.perform(get("/api/filmes/{id}", id)).andExpect(jsonPath("$.nota").value(9.5));
	}

	@Test
	void mediaComDoisAdministradoresEMinhaNotaPorAdministrador() throws Exception {
		int id = criar("Filme Dois Admins", 2020, "9.0");
		segundo = administradores.save(new Administrador("Segundo", "segundo@teste.local", "x"));
		var sessaoDele = new SessaoAdmin(mvc, tokens, segundo.getId());

		// O segundo administrador ainda não avaliou: vê minhaNota nula, mas a média é a do primeiro.
		mvc.perform(sessaoDele.get("/api/admin/filmes/{id}", id))
				.andExpect(jsonPath("$.minhaNota").doesNotExist());

		mvc.perform(sessaoDele.put("/api/admin/filmes/" + id, comNota(filmeJson("Filme Dois Admins", 2020), "6.0")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.minhaNota").value(6.0));

		mvc.perform(get("/api/filmes/{id}", id)).andExpect(jsonPath("$.nota").value(7.5));
		mvc.perform(admin.get("/api/admin/filmes/{id}", id)).andExpect(jsonPath("$.minhaNota").value(9.0));
		mvc.perform(sessaoDele.get("/api/admin/filmes/{id}", id)).andExpect(jsonPath("$.minhaNota").value(6.0));
	}

	@Test
	void notaVaziaNoPutRetiraSoAMinhaAvaliacao() throws Exception {
		int id = criar("Filme Sem Minha Nota", 2020, "9.0");
		segundo = administradores.save(new Administrador("Segundo", "segundo@teste.local", "x"));
		var sessaoDele = new SessaoAdmin(mvc, tokens, segundo.getId());
		mvc.perform(sessaoDele.put("/api/admin/filmes/" + id, comNota(filmeJson("Filme Sem Minha Nota", 2020), "5.0")))
				.andExpect(status().isOk());

		mvc.perform(admin.put("/api/admin/filmes/" + id, filmeJson("Filme Sem Minha Nota", 2020)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.minhaNota").doesNotExist());

		mvc.perform(get("/api/filmes/{id}", id)).andExpect(jsonPath("$.nota").value(5.0));
	}

	@Test
	void filmeSemAvaliacaoTemNotaNulaEFicaPorUltimoNaOrdemPorNota() throws Exception {
		int id = criar("Zzz Sem Nota", 2020, null);

		mvc.perform(get("/api/filmes/{id}", id)).andExpect(jsonPath("$.nota").doesNotExist());
		mvc.perform(get("/api/filmes").param("ordem", "nota").param("tamanho", "50"))
				.andExpect(jsonPath("$.itens", hasSize(11)))
				.andExpect(jsonPath("$.itens[10].titulo").value("Zzz Sem Nota"))
				.andExpect(jsonPath("$.itens[0].titulo").value("Interestelar"));
	}

	@Test
	void notaNovaReordenaOCatalogo() throws Exception {
		criar("Filme Nota Maxima", 2020, "10.0");

		mvc.perform(get("/api/filmes").param("ordem", "nota"))
				.andExpect(jsonPath("$.itens[0].titulo").value("Filme Nota Maxima"))
				.andExpect(jsonPath("$.itens[0].nota").value(10.0));
	}

	@ParameterizedTest
	@ValueSource(strings = {"10.5", "-1", "7.25", "100"})
	void notaForaDoLimiteOuComMuitasCasasDa400(String nota) throws Exception {
		mvc.perform(admin.post("/api/admin/filmes", comNota(filmeJson("Filme Nota Ruim", 2020), nota)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.nota").value("A nota vai de 0 a 10, como 8,7."));
	}

	@ParameterizedTest
	@ValueSource(strings = {"0", "0.0", "8.7", "10"})
	void notasNosLimitesSaoAceitas(String nota) throws Exception {
		mvc.perform(admin.post("/api/admin/filmes", comNota(filmeJson("Filme Nota Boa " + nota, 2020), nota)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.minhaNota").value(is(Double.valueOf(nota))));
	}

	private int criar(String titulo, int ano, String nota) throws Exception {
		var json = nota == null ? filmeJson(titulo, ano) : comNota(filmeJson(titulo, ano), nota);
		var resposta = mvc.perform(admin.post("/api/admin/filmes", json))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(resposta, "$.id");
	}

	private static String comNota(String json, String nota) {
		return json.substring(0, json.length() - 1) + ",\"nota\":" + nota + "}";
	}
}
