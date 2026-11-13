package br.com.djvi.cineguia.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.djvi.cineguia.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Painel do administrador (RF12). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class PainelIntegracaoTest extends AdminTestBase {

	@Test
	void totaisBatemComOBancoEOsRecentesSaoCinco() throws Exception {
		mvc.perform(admin.get("/api/admin/painel"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.filmes").value(filmes.count()))
				.andExpect(jsonPath("$.generos").value(generos.count()))
				.andExpect(jsonPath("$.classificacoes").value(classificacoes.count()))
				.andExpect(jsonPath("$.administradores").value(administradores.count()))
				.andExpect(jsonPath("$.generosSemFilme").value(generos.contarSemFilme()))
				.andExpect(jsonPath("$.recentes", hasSize(5)))
				.andExpect(jsonPath("$.recentes[0].classificacao.nome").isNotEmpty())
				.andExpect(jsonPath("$.recentes[0].generos").isNotEmpty());
		// o catálogo de demonstração deixa gêneros sem filme (Faroeste, por exemplo)
		assertThat(generos.contarSemFilme()).isPositive();
	}

	@Test
	void filmeNovoEntraNoMesNosTotaisEEmPrimeiroNosRecentes() throws Exception {
		var antes = filmes.count();
		var semFilmeAntes = generos.contarSemFilme();
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme Recente", 2024)))
				.andExpect(status().isCreated());
		var faroeste = generoId("Faroeste");
		mvc.perform(admin.post("/api/admin/filmes", filmeJson("Filme Faroeste", 2024,
						"https://exemplo.com/f.jpg", "https://plataforma.com/f", "[%d]".formatted(faroeste),
						classificacaoId("Livre"))))
				.andExpect(status().isCreated());

		mvc.perform(admin.get("/api/admin/painel"))
				.andExpect(jsonPath("$.filmes").value(antes + 2))
				.andExpect(jsonPath("$.filmesNoMes").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)))
				.andExpect(jsonPath("$.generosSemFilme").value(semFilmeAntes - 1))
				.andExpect(jsonPath("$.recentes", hasSize(5)))
				.andExpect(jsonPath("$.recentes[0].titulo").value("Filme Faroeste"))
				.andExpect(jsonPath("$.recentes[1].titulo").value("Filme Recente"));
	}
}
