package org.lapaloma.aadd.cine.procesos;

import java.io.File;
import java.time.LocalDate;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.lapaloma.aadd.cine.dao.IActorDAO;
import org.lapaloma.aadd.cine.dao.IDirectorDAO;
import org.lapaloma.aadd.cine.dao.IPaisDAO;
import org.lapaloma.aadd.cine.dao.IPeliculaDAO;
import org.lapaloma.aadd.cine.dao.IRepartoDAO;
import org.lapaloma.aadd.cine.dao.hbnt.ActorDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.DirectorDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.PaisDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.PeliculaDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.RepartoDaoHibernate;
import org.lapaloma.aadd.cine.gestores.GestorFicheroConfiguracion;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;
import org.lapaloma.aadd.cine.vo.Actor;
import org.lapaloma.aadd.cine.vo.Director;
import org.lapaloma.aadd.cine.vo.Pais;
import org.lapaloma.aadd.cine.vo.Pelicula;
import org.lapaloma.aadd.cine.vo.Reparto;
import org.lapaloma.aadd.cine.vo.RepartoId;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class ProcesadorPeliculasJSON {

	private IPeliculaDAO peliculaDAO = new PeliculaDaoHibernate();
	private IDirectorDAO directorDAO = new DirectorDaoHibernate();
	private IActorDAO actorDAO = new ActorDaoHibernate();
	private IPaisDAO paisDAO = new PaisDaoHibernate();
	private IRepartoDAO repartoDAO = new RepartoDaoHibernate();

	public void procesarFicheroInformacionFestival() {
		String rutaFichero = GestorFicheroConfiguracion.getValorfromClave("festival.fichero.json.ruta");
		File fichero = new File(rutaFichero);

		// Se asume que la información de Paises es correcta y ya existe en la BD
		ObjectMapper mapper = new ObjectMapper();
		JsonNode root = mapper.readTree(fichero);
		JsonNode nodoPeliculas = root.get("peliculas");

		// Procesar cada película enviada por el festival
		if (nodoPeliculas != null && nodoPeliculas.isArray()) {
			for (JsonNode nodoPelicula : nodoPeliculas) {
				procesarPelicula(nodoPelicula);
			}
		}
	}

	private void procesarPelicula(JsonNode nodoPelicula) {
		Transaction transaccion = null;
		// Usamos getCurrentSession para que todos los DAO usen la misma sesión y
		// transacción
		try (Session sesion = GestorSesionesHibernate.getCurrentSession()) {
			// Iniciar transacción
			transaccion = sesion.beginTransaction();

			// 1. Procesar Director Pelicula
			JsonNode nodoDirector = nodoPelicula.get("director");
			Director director = obtenerDirectorTrasProcesarlo(nodoDirector);

			// 2. Procesar Película
			String titulo = nodoPelicula.get("titulo").asString();
			Pelicula pelicula = peliculaDAO.obtenerPeliculaPorTitulo(titulo);

			String observacionJSON = nodoPelicula.get("observ").asString();

			// Obtener Pais de Localización (se asume que existe)
			Integer idPais = nodoPelicula.get("pais").asInt();
			Pais paisLocalizacion = paisDAO.obtenerEntidadPorClave(idPais);

			String idioma = nodoPelicula.get("idioma").asString();
			boolean color = nodoPelicula.get("color").asBoolean();
			int anyo = nodoPelicula.get("anyo").asInt();
			

			// Si la película no existe se crea nueva, si no se actualiza
			if (pelicula == null) {
				pelicula = new Pelicula();
				pelicula.setTitulo(titulo);
				pelicula.setAnyo(anyo);
				pelicula.setPaisLocalizacion(paisLocalizacion);
				pelicula.setDirector(director);
				pelicula.setIdioma(idioma);
				pelicula.setColor(color);
				pelicula.setObservacion(observacionJSON.substring(0, 50)); // Limitar a 50 caracteres (de la BBDD)

				peliculaDAO.insertarPelicula(pelicula);
			} else {
				pelicula.setTitulo(titulo);
				pelicula.setAnyo(anyo);
				pelicula.setPaisLocalizacion(paisLocalizacion);
				pelicula.setDirector(director);
				pelicula.setIdioma(idioma);
				pelicula.setColor(color);
				String obsActual = pelicula.getObservacion();
				if (obsActual!=null && !obsActual.contains(observacionJSON)) {
					obsActual += obsActual + " | " + observacionJSON;
				}else {
					obsActual = observacionJSON;
				} 
				pelicula.setObservacion(obsActual.substring(0, 50)); // Limitar a 50 caracteres (de la BBDD)

				peliculaDAO.actualizarPelicula(pelicula);
			}

			// 3. Procesar Reparto (y sus actores)
			JsonNode nodoReparto = nodoPelicula.get("reparto");
			procesarActoresYReparto(nodoReparto, pelicula);

			// Confirmar transacción
			transaccion.commit();
			
			System.out.println("Se ha procesado con éxito la película: " + titulo);
		} catch (Exception e) {
			if (transaccion != null && transaccion.isActive()) {
				transaccion.rollback();
			}
			System.err.println("Error procesando película. Se ha realizado rollback.");
			e.printStackTrace();
		}
	}

	private Director obtenerDirectorTrasProcesarlo(JsonNode nodoDirector) throws Exception {
		String nombreDirector = nodoDirector.get("nombre").asString();
		Director director = null;

		LocalDate fechaNacimiento = null;
		Pais paisNacimiento = null;
		if (nodoDirector.has("fechaNacimiento")) {
			fechaNacimiento = LocalDate.parse(nodoDirector.get("fechaNacimiento").asString());
		}
		if (nodoDirector.has("pais")) {
			Integer idPais = nodoDirector.get("pais").asInt();
			paisNacimiento = paisDAO.obtenerEntidadPorClave(idPais);
		}
		director = directorDAO.obtenerDirectorPorNombre(nombreDirector);
		// Si no existe, crear nuevo Director
		if (director == null) {
			director = new Director();
			director.setNombre(nombreDirector);
			director.setFechaNacimiento(fechaNacimiento);
			director.setPais(paisNacimiento);

			directorDAO.insertarDirector(director);
		} else {
			director.setNombre(nombreDirector);
			if (fechaNacimiento != null)
				director.setFechaNacimiento(fechaNacimiento);
			if (paisNacimiento != null)
				director.setPais(paisNacimiento);

			directorDAO.actualizarDirector(director);
		}
		return director;
	}

	private void procesarActoresYReparto(JsonNode nodoReparto, Pelicula pelicula) throws Exception {
		if (nodoReparto != null && nodoReparto.isArray()) {
			for (JsonNode nodoActorPeli : nodoReparto) {
				// Procesar Actor
				Actor actor = obtenerActorTrasProcesarlo(nodoActorPeli);

				// Procesar Reparto
				String personaje = nodoActorPeli.get("personaje").asString();
				RepartoId idReparto = new RepartoId(actor.getIdentificador(), pelicula.getIdentificador());
				Reparto reparto = repartoDAO.obtenerEntidadPorClave(idReparto);

				if (reparto == null) {
					reparto = new Reparto();
					reparto.setIdReparto(idReparto);
					reparto.setActor(actor);
					reparto.setPelicula(pelicula);
					reparto.setPersonaje(personaje);
					
					repartoDAO.insertarReparto(reparto);
				} else {
					reparto.setPersonaje(personaje);
					repartoDAO.actualizarReparto(reparto);
				}
			}
		}

	}

	private Actor obtenerActorTrasProcesarlo(JsonNode nodoActor) throws Exception {
		Actor actor = null;

		String nombreActor = nodoActor.get("nombre").asString();
		actor = actorDAO.obtenerActorPorNombre(nombreActor);

		Integer idPais = nodoActor.get("pais").asInt();
		Pais paisActor = paisDAO.obtenerEntidadPorClave(idPais);

		// Si no existe, crear nuevo Actor en caso contrario actualizar país
		if (actor == null) {
			actor = new Actor();
			actor.setNombre(nombreActor);
			actor.setPais(paisActor);
			
			actorDAO.insertarActor(actor);
		} else {
			actor.setPais(paisActor);
			actorDAO.actualizarActor(actor);
		}
		return actor;
	}

}
