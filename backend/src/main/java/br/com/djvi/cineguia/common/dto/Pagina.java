package br.com.djvi.cineguia.common.dto;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/** Página de resultados da API (RF09). {@code pagina} começa em 0; além do fim, {@code itens} vem vazio. */
public record Pagina<T>(List<T> itens, int pagina, int tamanho, long totalItens, int totalPaginas) {

	public static <E, T> Pagina<T> from(Page<E> page, Function<E, T> conversor) {
		return new Pagina<>(page.getContent().stream().map(conversor).toList(), page.getNumber(),
				page.getSize(), page.getTotalElements(), page.getTotalPages());
	}
}
