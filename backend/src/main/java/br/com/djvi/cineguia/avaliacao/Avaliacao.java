package br.com.djvi.cineguia.avaliacao;

import br.com.djvi.cineguia.admin.Administrador;
import br.com.djvi.cineguia.filme.Filme;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/** Nota de 0 a 10 dada por um administrador a um filme (RF20). Cada par filme+admin tem uma só. */
@Entity
@Table(name = "avaliacao",
		uniqueConstraints = @UniqueConstraint(name = "uq_avaliacao_filme_admin",
				columnNames = {"filme_id", "administrador_id"}))
public class Avaliacao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "filme_id", nullable = false)
	private Filme filme;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "administrador_id", nullable = false)
	private Administrador administrador;

	@Column(nullable = false, precision = 3, scale = 1)
	private BigDecimal nota;

	@CreationTimestamp
	@Column(name = "criado_em", nullable = false, updatable = false)
	private OffsetDateTime criadoEm;

	@UpdateTimestamp
	@Column(name = "atualizado_em", nullable = false)
	private OffsetDateTime atualizadoEm;

	protected Avaliacao() {
	}

	public Avaliacao(Filme filme, Administrador administrador, BigDecimal nota) {
		this.filme = filme;
		this.administrador = administrador;
		this.nota = nota;
	}

	public Integer getId() {
		return id;
	}

	public Filme getFilme() {
		return filme;
	}

	public Administrador getAdministrador() {
		return administrador;
	}

	public BigDecimal getNota() {
		return nota;
	}

	public void setNota(BigDecimal nota) {
		this.nota = nota;
	}

	public OffsetDateTime getCriadoEm() {
		return criadoEm;
	}

	public OffsetDateTime getAtualizadoEm() {
		return atualizadoEm;
	}

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof Avaliacao outra && id != null && id.equals(outra.getId()));
	}

	@Override
	public int hashCode() {
		return Avaliacao.class.hashCode();
	}
}
