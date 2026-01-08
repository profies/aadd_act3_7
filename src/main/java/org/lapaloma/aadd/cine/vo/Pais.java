package org.lapaloma.aadd.cine.vo;

import jakarta.persistence.*;

@Entity
@Table(name = "pais")
public class Pais {
    @Id
    @Column(name = "identificador")
    private Integer identificador;

    @Column(name = "nombre_pais" , length = 50)
    private String nombrePais;
    
    @Column(name = "capital" , length = 20)
    private String capital;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cod_continente")
    private Continente continente;

	public Integer getIdentificador() {
		return identificador;
	}

	public void setIdentificador(Integer identificador) {
		this.identificador = identificador;
	}

	public String getNombrePais() {
		return nombrePais;
	}

	public void setNombrePais(String nombrePais) {
		this.nombrePais = nombrePais;
	}

	public String getCapital() {
		return capital;
	}

	public void setCapital(String capital) {
		this.capital = capital;
	}

	public Continente getContinente() {
		return continente;
	}

	public void setContinente(Continente continente) {
		this.continente = continente;
	}

	@Override
	public String toString() {
		return "Pais [identificador=" + identificador + ", nombrePais=" + nombrePais + ", capital=" + capital
				+ ", continente=" + continente + "]\n";
	}
    
}
