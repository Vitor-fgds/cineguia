package br.com.djvi.cineguia.filme;

import br.com.djvi.cineguia.classificacao.Classificacao;
import br.com.djvi.cineguia.genero.Genero;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.UpdateTimestamp;

/** Filme do catálogo. Regras de gênero e classificação (RN02) são validadas no service. */
@Entity
@Table(name = "filme")
public class Filme {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 150)
	private String titulo;

	@Column(nullable = false, columnDefinition = "text")
	private String sinopse;

	@Column(name = "imagem_url", nullable = false, length = 500)
	private String imagemUrl;

	@Column(name = "link_streaming", nullable = false, length = 500)
	private String linkStreaming;

	@Column(length = 50)
	private String plataforma;

	@Column(name = "ano_lancamento", nullable = false)
	private Short anoLancamento;

	@Column(name = "duracao_min")
	private Short duracaoMin;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "classificacao_id", nullable = false)
	private Classificacao classificacao;

	@ManyToMany
	@JoinTable(name = "filme_genero",
			joinColumns = @JoinColumn(name = "filme_id"),
			inverseJoinColumns = @JoinColumn(name = "genero_id"))
	private Set<Genero> generos = new LinkedHashSet<>();

	/** Média das avaliações dos administradores (RF20); nula sem avaliações. Somente leitura. */
	@Formula("(select round(avg(a.nota), 1) from avaliacao a where a.filme_id = id)")
	private BigDecimal nota;

	@CreationTimestamp
	@Column(name = "criado_em", nullable = false, updatable = false)
	private OffsetDateTime criadoEm;

	@UpdateTimestamp
	@Column(name = "atualizado_em", nullable = false)
	private OffsetDateTime atualizadoEm;

	protected Filme() {
	}

	public Filme(String titulo, String sinopse, String imagemUrl, String linkStreaming,
			short anoLancamento, Classificacao classificacao) {
		this.titulo = titulo;
		this.sinopse = sinopse;
		this.imagemUrl = imagemUrl;
		this.linkStreaming = linkStreaming;
		this.anoLancamento = anoLancamento;
		this.classificacao = classificacao;
	}

	/** Troca todos os dados editáveis. Renova {@code atualizadoEm} mesmo se nada mudou. */
	public void atualizar(String titulo, String sinopse, String imagemUrl, String linkStreaming,
			String plataforma, short anoLancamento, Short duracaoMin, Classificacao classificacao,
			Set<Genero> novosGeneros) {
		this.titulo = titulo;
		this.sinopse = sinopse;
		this.imagemUrl = imagemUrl;
		this.linkStreaming = linkStreaming;
		this.plataforma = plataforma;
		this.anoLancamento = anoLancamento;
		this.duracaoMin = duracaoMin;
		this.classificacao = classificacao;
		this.generos.clear();
		this.generos.addAll(novosGeneros);
		this.atualizadoEm = OffsetDateTime.now();
	}

	public Integer getId() {
		return id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getSinopse() {
		return sinopse;
	}

	public void setSinopse(String sinopse) {
		this.sinopse = sinopse;
	}

	public String getImagemUrl() {
		return imagemUrl;
	}

	public void setImagemUrl(String imagemUrl) {
		this.imagemUrl = imagemUrl;
	}

	public String getLinkStreaming() {
		return linkStreaming;
	}

	public void setLinkStreaming(String linkStreaming) {
		this.linkStreaming = linkStreaming;
	}

	public String getPlataforma() {
		return plataforma;
	}

	public void setPlataforma(String plataforma) {
		this.plataforma = plataforma;
	}

	public Short getAnoLancamento() {
		return anoLancamento;
	}

	public void setAnoLancamento(Short anoLancamento) {
		this.anoLancamento = anoLancamento;
	}

	public Short getDuracaoMin() {
		return duracaoMin;
	}

	public void setDuracaoMin(Short duracaoMin) {
		this.duracaoMin = duracaoMin;
	}

	public Classificacao getClassificacao() {
		return classificacao;
	}

	public void setClassificacao(Classificacao classificacao) {
		this.classificacao = classificacao;
	}

	public Set<Genero> getGeneros() {
		return generos;
	}

	public BigDecimal getNota() {
		return nota;
	}

	public OffsetDateTime getCriadoEm() {
		return criadoEm;
	}

	public OffsetDateTime getAtualizadoEm() {
		return atualizadoEm;
	}

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof Filme outro && id != null && id.equals(outro.getId()));
	}

	@Override
	public int hashCode() {
		return Filme.class.hashCode();
	}
}
