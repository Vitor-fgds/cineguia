package br.com.djvi.cineguia.genero;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Gênero do filme (Drama, Comédia...). */
@Entity
@Table(name = "genero")
public class Genero {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 60)
	private String nome;

	protected Genero() {
	}

	public Genero(String nome) {
		this.nome = nome;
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

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof Genero outro && id != null && id.equals(outro.getId()));
	}

	@Override
	public int hashCode() {
		return Genero.class.hashCode();
	}
}
