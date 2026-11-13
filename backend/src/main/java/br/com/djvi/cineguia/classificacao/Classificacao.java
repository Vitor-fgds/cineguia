package br.com.djvi.cineguia.classificacao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Classificação indicativa (Livre, 10 anos, 12 anos...). */
@Entity
@Table(name = "classificacao")
public class Classificacao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 40)
	private String nome;

	@Column(length = 120)
	private String descricao;

	protected Classificacao() {
	}

	public Classificacao(String nome, String descricao) {
		this.nome = nome;
		this.descricao = descricao;
	}

	public Integer getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof Classificacao outra && id != null && id.equals(outra.getId()));
	}

	@Override
	public int hashCode() {
		return Classificacao.class.hashCode();
	}
}
