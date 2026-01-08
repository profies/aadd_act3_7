package org.lapaloma.aadd.cine.vo;

import jakarta.persistence.*;

@Entity
@Table(name = "reparto")
public class Reparto {

	@EmbeddedId
	private RepartoId idReparto;

    @ManyToOne(fetch = FetchType.EAGER) 
    @MapsId("idActor")  // Esto mapea a idActor en RepartoId	
    @JoinColumn(name = "id_actor")
    private Actor actor;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("idPelicula")  // Esto mapea a idPelicula en RepartoId
    @JoinColumn(name = "id_pelicula")
    private Pelicula pelicula;

    @Column(name = "personaje", length = 50, nullable = false)
    private String personaje;

	public Actor getActor() {
		return actor;
	}

	public void setActor(Actor actor) {
		this.actor = actor;
	}

	public Pelicula getPelicula() {
		return pelicula;
	}

	public void setPelicula(Pelicula pelicula) {
		this.pelicula = pelicula;
	}

	public String getPersonaje() {
		return personaje;
	}

	public void setPersonaje(String personaje) {
		this.personaje = personaje;
	}
	public RepartoId getIdReparto() {
		return idReparto;
	}

	public void setIdReparto(RepartoId idReparto) {
		this.idReparto = idReparto;
	}

	@Override
	public String toString() {
		return "Reparto [actor=" + actor + ", pelicula=" + pelicula + ", personaje=" + personaje + "]\n";
	}
 }
