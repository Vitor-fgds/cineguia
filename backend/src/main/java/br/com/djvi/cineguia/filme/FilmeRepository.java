package br.com.djvi.cineguia.filme;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Consultas do catálogo público. A classificação vem junto (EntityGraph); os gêneros são
 * carregados em lote pelo {@code default_batch_fetch_size}, então a listagem não tem N+1.
 */
public interface FilmeRepository extends JpaRepository<Filme, Integer> {

	@EntityGraph(attributePaths = "classificacao")
	@Query("select f from Filme f order by lower(f.titulo), f.id")
	List<Filme> listarTodos();

	/** {@code padrao} já vem com curingas e com {@code \}, {@code %} e {@code _} escapados. */
	@EntityGraph(attributePaths = "classificacao")
	@Query("""
			select f from Filme f
			where cast(function('f_unaccent', lower(f.titulo)) as String)
			      like cast(function('f_unaccent', lower(:padrao)) as String) escape '\\'
			order by lower(f.titulo), f.id""")
	List<Filme> buscarPorTitulo(@Param("padrao") String padrao);

	@EntityGraph(attributePaths = "classificacao")
	@Query("""
			select f from Filme f
			where exists (select 1 from f.generos g where g.id = :generoId)
			order by lower(f.titulo), f.id""")
	List<Filme> listarPorGenero(@Param("generoId") Integer generoId);

	@EntityGraph(attributePaths = "classificacao")
	@Query("""
			select f from Filme f
			where f.classificacao.id = :classificacaoId
			order by lower(f.titulo), f.id""")
	List<Filme> listarPorClassificacao(@Param("classificacaoId") Integer classificacaoId);

	@EntityGraph(attributePaths = "classificacao")
	@Query("""
			select f from Filme f
			where f.id <> :id
			  and exists (select 1 from f.generos g where g.id in :generoIds)
			order by lower(f.titulo), f.id""")
	List<Filme> relacionados(@Param("id") Integer id, @Param("generoIds") Collection<Integer> generoIds,
			Limit limite);

	@EntityGraph(attributePaths = {"classificacao", "generos"})
	Optional<Filme> findComDetalhesById(Integer id);

	/** RN05: mesma regra do índice {@code uq_filme_titulo_ano}. {@code ignorarId = 0} no cadastro. */
	@Query("""
			select count(f) > 0 from Filme f
			where f.anoLancamento = :ano
			  and f.id <> :ignorarId
			  and cast(function('f_unaccent', lower(f.titulo)) as String)
			      = cast(function('f_unaccent', lower(:titulo)) as String)""")
	boolean existeTituloAno(@Param("titulo") String titulo, @Param("ano") Short ano,
			@Param("ignorarId") Integer ignorarId);

	@EntityGraph(attributePaths = "classificacao")
	List<Filme> findTop5ByOrderByCriadoEmDescIdDesc();

	long countByCriadoEmGreaterThanEqual(OffsetDateTime inicio);
}
