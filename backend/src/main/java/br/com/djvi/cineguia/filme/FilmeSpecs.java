package br.com.djvi.cineguia.filme;

import br.com.djvi.cineguia.genero.Genero;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/** Filtros combináveis do catálogo (RF05). Filtro vazio não restringe nada. */
final class FilmeSpecs {

	private FilmeSpecs() {
	}

	/** Título contém o termo, sem diferenciar maiúsculas e acentos. */
	static Specification<Filme> tituloContem(String termo) {
		if (termo == null || termo.isBlank()) {
			return Specification.unrestricted();
		}
		var padrao = "%" + escaparCuringas(termo.strip()) + "%";
		return (root, query, cb) -> cb.like(
				cb.function("f_unaccent", String.class, cb.lower(root.get("titulo"))),
				cb.function("f_unaccent", String.class, cb.literal(padrao.toLowerCase(Locale.ROOT))),
				'\\');
	}

	/** Subconsulta em vez de join: não duplica linhas nem exige DISTINCT. */
	static Specification<Filme> temGenero(Integer generoId) {
		if (generoId == null) {
			return Specification.unrestricted();
		}
		return (root, query, cb) -> {
			var sub = query.subquery(Integer.class);
			var filme = sub.correlate(root);
			var genero = filme.<Filme, Genero>join("generos");
			sub.select(cb.literal(1)).where(cb.equal(genero.get("id"), generoId));
			return cb.exists(sub);
		};
	}

	static Specification<Filme> daClassificacao(Integer classificacaoId) {
		if (classificacaoId == null) {
			return Specification.unrestricted();
		}
		return (root, query, cb) -> cb.equal(root.get("classificacao").get("id"), classificacaoId);
	}

	static Specification<Filme> catalogo(String q, Integer genero, Integer classificacao) {
		return Specification.allOf(tituloContem(q), temGenero(genero), daClassificacao(classificacao));
	}

	/** O usuário digita texto, não padrão: {@code \}, {@code %} e {@code _} valem por eles mesmos. */
	private static String escaparCuringas(String termo) {
		return termo.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}
}
