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
}
