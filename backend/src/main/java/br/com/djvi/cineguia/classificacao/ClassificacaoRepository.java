package br.com.djvi.cineguia.classificacao;

import br.com.djvi.cineguia.classificacao.dto.ClassificacaoResponse;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClassificacaoRepository extends JpaRepository<Classificacao, Integer> {

	/** Uma única consulta; a ordem do id segue a faixa etária (Livre, 10, 12...). */
	@Query("""
			select new br.com.djvi.cineguia.classificacao.dto.ClassificacaoResponse(c.id, c.nome, c.descricao,
				(select count(f) from Filme f where f.classificacao = c))
			from Classificacao c
			order by c.id""")
	List<ClassificacaoResponse> listarComQtdFilmes();

	@Query("""
			select new br.com.djvi.cineguia.classificacao.dto.ClassificacaoResponse(c.id, c.nome, c.descricao,
				(select count(f) from Filme f where f.classificacao = c))
			from Classificacao c
			where c.id = :id""")
	Optional<ClassificacaoResponse> buscarComQtdFilmes(@Param("id") Integer id);

	/** Mesma comparação do protótipo: sem maiúsculas e sem acentos. {@code ignorarId = 0} no cadastro. */
	@Query("""
			select count(c) > 0 from Classificacao c
			where c.id <> :ignorarId
			  and cast(function('f_unaccent', lower(c.nome)) as String)
			      = cast(function('f_unaccent', lower(:nome)) as String)""")
	boolean existeNome(@Param("nome") String nome, @Param("ignorarId") Integer ignorarId);

	@Query("select count(f) from Filme f where f.classificacao.id = :id")
	long contarFilmes(@Param("id") Integer id);
}
