package org.lapaloma.aadd.cine.vo;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;


@Embeddable
public class RepartoId implements Serializable {
	private static final long serialVersionUID = 6142631595518522640L;

	@Column(name = "id_actor")
	private Integer idActor;
	
	@Column(name = "id_pelicula")
    private Integer idPelicula;

    public RepartoId() {
    }

    public RepartoId(Integer idActor, Integer idPelicula) {
        this.idActor = idActor;
        this.idPelicula = idPelicula;
    }

    @Override
    public boolean equals(Object o) {
        RepartoId idReparto= (RepartoId) o;
        return Objects.equals(idActor, idReparto.idActor) && Objects.equals(idPelicula, idReparto.idPelicula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idActor, idPelicula);
    }

	public Integer getIdActor() {
		return idActor;
	}

	public void setIdActor(Integer idActor) {
		this.idActor = idActor;
	}

	public Integer getIdPelicula() {
		return idPelicula;
	}

	public void setIdPelicula(Integer idPelicula) {
		this.idPelicula = idPelicula;
	}

	@Override
	public String toString() {
		return "RepartoId [idActor=" + idActor + ", idPelicula=" + idPelicula + "]";
	}

}
