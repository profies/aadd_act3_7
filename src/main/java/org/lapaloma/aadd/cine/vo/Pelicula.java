package org.lapaloma.aadd.cine.vo;

import jakarta.persistence.*;

@Entity
@Table(name = "pelicula")
public class Pelicula {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="identificador")
    private Integer identificador;
    
    @Column(name="titulo")
    private String titulo;
    
    @Column(name="anyo", nullable = false)
    private Integer anyo;

    @Column(name="idioma", length = 50)
    private String idioma;

    @Column(name="color", columnDefinition = "boolean")
    private Boolean color;

    @Column(name="observ")
    private String observacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pais")
    private Pais paisLocalizacion;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_director", nullable = false)
    private Director director;

	public Integer getIdentificador() {
		return identificador;
	}

	public void setIdentificador(Integer identificador) {
		this.identificador = identificador;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public Integer getAnyo() {
		return anyo;
	}

	public void setAnyo(Integer anyo) {
		this.anyo = anyo;
	}

	public String getIdioma() {
		return idioma;
	}

	public void setIdioma(String idioma) {
		this.idioma = idioma;
	}

	public Boolean getColor() {
		return color;
	}

	public void setColor(Boolean color) {
		this.color = color;
	}

	public String getObservacion() {
		return observacion;
	}

	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}

	public Pais getPaisLocalizacion() {
		return paisLocalizacion;
	}

	public void setPaisLocalizacion(Pais paisLocalizacion) {
		this.paisLocalizacion = paisLocalizacion;
	}

	public Director getDirector() {
		return director;
	}

	public void setDirector(Director director) {
		this.director = director;
	}

	@Override
	public String toString() {
		return "Pelicula [identificador=" + identificador + ", titulo=" + titulo + ", anyo=" + anyo + ", idioma="
				+ idioma + ", color=" + color + ", observacion=" + observacion + ", paisLocalizacion="
				+ paisLocalizacion + ", director=" + director + "]\n";
	}


}
