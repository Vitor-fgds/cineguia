package br.com.djvi.cineguia.genero;

import br.com.djvi.cineguia.genero.dto.GeneroResponse;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GeneroRepository extends JpaRepository<Genero, Integer> {

	/** Uma única consulta traz os gêneros e a contagem de filmes de cada um. */
	@Query("""
			select new br.com.djvi.cineguia.genero.dto.GeneroResponse(g.id, g.nome,
				(select count(f) from Filme f join f.generos x where x = g))
			from Genero g
			order by lower(g.nome), g.id""")
	List<GeneroResponse> listarComQtdFilmes();

	@Query("""
			select new br.com.djvi.cineguia.genero.dto.GeneroResponse(g.id, g.nome,
				(select count(f) from Filme f join f.generos x where x = g))
			from Genero g
			where g.id = :id""")
	Optional<GeneroResponse> buscarComQtdFilmes(@Param("id") Integer id);

	/** Mesma comparação do protótipo: sem maiúsculas e sem acentos. {@code ignorarId = 0} no cadastro. */
	@Query("""
			select count(g) > 0 from Genero g
			where g.id <> :ignorarId
			  and cast(function('f_unaccent', lower(g.nome)) as String)
			      = cast(function('f_unaccent', lower(:nome)) as String)""")
	boolean existeNome(@Param("nome") String nome, @Param("ignorarId") Integer ignorarId);

	@Query("select count(f) from Filme f join f.generos g where g.id = :id")
	long contarFilmes(@Param("id") Integer id);

	@Query("select count(g) from Genero g where not exists (select 1 from Filme f join f.generos x where x = g)")
	long contarSemFilme();
}
