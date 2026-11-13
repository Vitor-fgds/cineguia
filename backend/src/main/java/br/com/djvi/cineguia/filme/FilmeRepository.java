package br.com.djvi.cineguia.filme;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Consultas do catálogo público. A classificação vem junto (EntityGraph); os gêneros são
 * carregados em lote pelo {@code default_batch_fetch_size}, então a listagem não tem N+1.
 */
public interface FilmeRepository extends JpaRepository<Filme, Integer>, JpaSpecificationExecutor<Filme> {

	/** Catálogo paginado (RF05, RF09). A classificação vem junto; os gêneros, em lote. */
	@Override
	@EntityGraph(attributePaths = "classificacao")
	Page<Filme> findAll(Specification<Filme> spec, Pageable pageable);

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
