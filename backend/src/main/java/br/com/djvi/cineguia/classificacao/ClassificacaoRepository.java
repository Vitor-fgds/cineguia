package br.com.djvi.cineguia.classificacao;

import br.com.djvi.cineguia.classificacao.dto.ClassificacaoResponse;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ClassificacaoRepository extends JpaRepository<Classificacao, Integer> {

	/** Uma única consulta; a ordem do id segue a faixa etária (Livre, 10, 12...). */
	@Query("""
			select new br.com.djvi.cineguia.classificacao.dto.ClassificacaoResponse(c.id, c.nome, c.descricao,
				(select count(f) from Filme f where f.classificacao = c))
			from Classificacao c
			order by c.id""")
	List<ClassificacaoResponse> listarComQtdFilmes();
}
