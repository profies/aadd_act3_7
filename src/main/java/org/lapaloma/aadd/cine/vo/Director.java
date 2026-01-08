package org.lapaloma.aadd.cine.vo;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "director")
public class Director {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="identificador")
    private Integer identificador;
    
    @Column(name="nombre", length = 50)
    private String nombre;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pais")
    private Pais pais;
    
    @Column(name="fecha_nacimiento")
    private LocalDate fechaNacimiento;

	public Integer getIdentificador() {
		return identificador;
	}


	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}

	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(LocalDate fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	@Override
	public String toString() {
		return "Director [identificador=" + identificador + ", nombre=" + nombre + ", pais=" + pais
				+ ", fechaNacimiento=" + fechaNacimiento + "]\n";
	}
}
