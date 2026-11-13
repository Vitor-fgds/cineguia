package br.com.djvi.cineguia.avaliacao;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Integer> {

	/** Upsert atômico (RF20): uma avaliação por filme e administrador, sem corrida entre pedidos. */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query(value = """
			insert into avaliacao (filme_id, administrador_id, nota)
			values (:filmeId, :adminId, :nota)
			on conflict (filme_id, administrador_id)
			do update set nota = excluded.nota, atualizado_em = now()""", nativeQuery = true)
	void gravar(@Param("filmeId") Integer filmeId, @Param("adminId") Integer adminId,
			@Param("nota") BigDecimal nota);

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("delete from Avaliacao a where a.filme.id = :filmeId and a.administrador.id = :adminId")
	void remover(@Param("filmeId") Integer filmeId, @Param("adminId") Integer adminId);

	@Query("select a.nota from Avaliacao a where a.filme.id = :filmeId and a.administrador.id = :adminId")
	Optional<BigDecimal> notaDe(@Param("filmeId") Integer filmeId, @Param("adminId") Integer adminId);
}
