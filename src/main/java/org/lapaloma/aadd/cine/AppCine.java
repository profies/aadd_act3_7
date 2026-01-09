package org.lapaloma.aadd.cine;

import java.time.LocalDate;
import java.util.List;

import org.lapaloma.aadd.cine.dao.IOperacionesDAOEntidad;
import org.lapaloma.aadd.cine.dao.hbnt.ActorDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.ContinenteDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.DirectorDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.PaisDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.PeliculaDaoHibernate;
import org.lapaloma.aadd.cine.procesos.ProcesadorPeliculasJSON;
import org.lapaloma.aadd.cine.servicio.ActorService;
import org.lapaloma.aadd.cine.servicio.ContinenteService;
import org.lapaloma.aadd.cine.servicio.DirectorService;
import org.lapaloma.aadd.cine.servicio.PaisService;
import org.lapaloma.aadd.cine.servicio.PeliculaService;
import org.lapaloma.aadd.cine.vo.Actor;
import org.lapaloma.aadd.cine.vo.Continente;
import org.lapaloma.aadd.cine.vo.Director;
import org.lapaloma.aadd.cine.vo.Pais;
import org.lapaloma.aadd.cine.vo.Pelicula;

/**
 *
 * AppMapaMundi: Clase que realiza ....
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 5 dic 2025
 * 
 * 
 */

public class AppCine {

	public static void main(String[] args) {
		AppCine app = new AppCine();

		app.procesarFicheroJSON();
	}

	private void procesarFicheroJSON() {
		ProcesadorPeliculasJSON procesador = new ProcesadorPeliculasJSON();
		procesador.procesarFicheroInformacionFestival();
		
		/*
		probarOperacionesContinente();
		
		probarOperacionesPais();
		
		probarOperacionesDirector();
		
		probarOperacionesPelicula();
		
		probarOperacionesActor();
		*/
	}

	private void probarOperacionesContinente() {
		IOperacionesDAOEntidad<Continente, String> iDaoContinente = new ContinenteDaoHibernate();

		// Lista de Continentes
		List<Continente> listaCcontinentes = iDaoContinente.obtenerListaTodasEntidades();
		System.out.println("obtenerListaTodasEntidades: " + listaCcontinentes);

		// Continente por ID
		Continente continente = iDaoContinente.obtenerEntidadPorClave("02");
		System.out.println("obtenerEntidadPorID: " + continente);

		// Insertar continente
		Continente continente2 = new Continente();
		continente2.setCodigo("06");
		continente2.setNombre("Antartida");
		iDaoContinente.crearEntidad(continente2);
		System.out.println("crearEntidad: " + continente2);

		// Actualizar continente
		continente.setNombre("América del norte y del sur");
		iDaoContinente.actualizarEntidad(continente);
		System.out.println("actualizarEntidad: " + continente);

		// Borrar continente
		String codigoContinente = "02";
		ContinenteService servicioContinente = new ContinenteService();
		servicioContinente.borrarContinenteYReferencias(codigoContinente);
		System.out.println("borrarEntidadPorClave: Continente - " + codigoContinente);
	}

	private void probarOperacionesPais() {
		IOperacionesDAOEntidad<Pais, Integer> iDaoPais = new PaisDaoHibernate();

		// Lista de Paises
		List<Pais> listaPaises = iDaoPais.obtenerListaTodasEntidades();
		System.out.println("obtenerListaTodasEntidades: " + listaPaises);

		// Pais por ID
		Pais pais = iDaoPais.obtenerEntidadPorClave(152);
		System.out.println("obtenerEntidadPorID: " + pais);

		// Insertar Pais
		Pais pais2 = new Pais();
		Continente continente = new Continente();
		continente.setCodigo("04");
		pais2.setIdentificador(200);
		pais2.setNombrePais("El país de la Maravillas");
		pais2.setCapital("Wonderland");
		pais2.setContinente(continente);
		iDaoPais.crearEntidad(pais2);
		System.out.println("crearEntidad: " + pais2);

		// Actualizar Pais
		pais.setCapital("Magerit");
		iDaoPais.actualizarEntidad(pais);
		System.out.println("actualizarEntidad: " + pais);

		// Borrar Pais
		int idPais = 71;
		PaisService servicioPais = new PaisService();
		servicioPais.borrarPaisYReferencias(idPais);
		System.out.println("borrarEntidadPorClave: Pais - " + idPais);
	}

	private void probarOperacionesDirector() {
		IOperacionesDAOEntidad<Director, Integer> iDaoDirector = new DirectorDaoHibernate();

		// Lista de Directores
		List<Director> listaDirectores = iDaoDirector.obtenerListaTodasEntidades();
		System.out.println("obtenerListaTodasEntidades: " + listaDirectores);

		// Director por ID
		Director director = iDaoDirector.obtenerEntidadPorClave(1);
		System.out.println("obtenerEntidadPorID: " + director);

		// Insertar Director
		// Pais por ID
		IOperacionesDAOEntidad<Pais, Integer> iDaoPais = new PaisDaoHibernate();
		Pais pais = iDaoPais.obtenerEntidadPorClave(152);

		Director director2 = new Director();
		LocalDate fechaNacimiento = LocalDate.of(1973, 5, 9);
		director2.setFechaNacimiento(fechaNacimiento);
		director2.setNombre("Rodrigo Cortés");
		director2.setPais(pais);
		iDaoDirector.crearEntidad(director2);
		System.out.println("crearEntidad: " + director2);

		// Actualizar Director
		director.setNombre("Woody Aaallen");
		iDaoDirector.actualizarEntidad(director);
		System.out.println("actualizarEntidad: " + director);

		// Borrar Director
		int idDirector = 3;
		DirectorService directorService = new DirectorService();
		directorService.borrarDirectorYReferencias(idDirector);
		System.out.println("borrarEntidadPorClave: Director - " + idDirector);
	}

	private void probarOperacionesPelicula() {
		IOperacionesDAOEntidad<Pelicula, Integer> iDaoPelicula = new PeliculaDaoHibernate();

		// Lista de Peliculas
		List<Pelicula> listaPeliculas = iDaoPelicula.obtenerListaTodasEntidades();
		System.out.println("obtenerListaTodasEntidades: " + listaPeliculas);

		// Pelicula por ID
		Pelicula pelicula = iDaoPelicula.obtenerEntidadPorClave(3);
		System.out.println("obtenerEntidadPorID: " + pelicula);

		// Insertar Director
		// Director por ID
		IOperacionesDAOEntidad<Director, Integer> iDaoDirector = new DirectorDaoHibernate();
		Director director = iDaoDirector.obtenerEntidadPorClave(1);
		// Pais por ID
		IOperacionesDAOEntidad<Pais, Integer> iDaoPais = new PaisDaoHibernate();
		Pais paisLocalizacion = iDaoPais.obtenerEntidadPorClave(152);

		Pelicula pelicula2 = new Pelicula();
		pelicula2.setTitulo("Midnight in Paris");
		pelicula2.setPaisLocalizacion(paisLocalizacion);
		pelicula2.setDirector(director);
		pelicula2.setAnyo(2011);
		pelicula2.setColor(true);
		pelicula2.setIdioma("Inglés");
		pelicula2.setObservacion("No relevantes");
		iDaoPelicula.crearEntidad(pelicula2);
		System.out.println("crearEntidad: " + pelicula2);

		// Actualizar Película
		pelicula2.setObservacion("Hay breves escenas ambientadas en Versalles");
		iDaoPelicula.actualizarEntidad(pelicula2);
		System.out.println("actualizarEntidad: " + director);

		// Borrar Película
		int idPelicula = 3;
		PeliculaService peliculaService = new PeliculaService();
		peliculaService.borrarPeliculaYReferencias(idPelicula);
		System.out.println("borrarEntidadPorClave: Película - " + idPelicula);
	}

	private void probarOperacionesActor() {
		IOperacionesDAOEntidad<Actor, Integer> iDaoActor = new ActorDaoHibernate();

		// Lista de Actores
		List<Actor> listaActores = iDaoActor.obtenerListaTodasEntidades();
		System.out.println("obtenerListaTodasEntidades: " + listaActores);

		// Actor por ID
		Actor actor = iDaoActor.obtenerEntidadPorClave(3);
		System.out.println("obtenerEntidadPorID: " + actor);

		// Insertar Actor
		// Pais por ID
		IOperacionesDAOEntidad<Pais, Integer> iDaoPais = new PaisDaoHibernate();
		Pais paisNacimiento = iDaoPais.obtenerEntidadPorClave(152);

		Actor actor2 = new Actor();
		actor2.setNombre("Ryan Reynold");
		actor2.setPais(paisNacimiento);
		iDaoActor.crearEntidad(actor2);
		System.out.println("crearEntidad: " + actor2);

		// Actualizar Actor
		actor2.setNombre("Ryan Reynolds");
		iDaoActor.actualizarEntidad(actor2);
		System.out.println("actualizarEntidad: " + actor2);

		// Borrar Actor
		int idActor = 4;
		ActorService actorService = new ActorService();
		actorService.borrarActorYReferencias(idActor);
		System.out.println("borrarEntidadPorClave: Actor - " + idActor);
	}

}
