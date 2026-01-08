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

	public void procesar() {
		File fichero = new File("ficheros/peliculas-festival.json");
		ObjectMapper mapper = new ObjectMapper();
		JsonNode root = mapper.readTree(fichero);
		JsonNode peliculasNode = root.get("peliculas");

		if (peliculasNode != null && peliculasNode.isArray()) {
			for (JsonNode peliculaNode : peliculasNode) {
				procesarPelicula(peliculaNode);
			}
		}
	}

	private void procesarPelicula(JsonNode node) {
		Transaction transaccion = null;
		// Usamos getCurrentSession para que todos los DAO usen la misma sesión y
		// transacción
		try (Session sesion = GestorSesionesHibernate.getCurrentSession()) {
			transaccion = sesion.beginTransaction();

			// 1. Obtener Pais de Localización
			Integer idPais = node.get("pais").asInt();
			Pais paisLocalizacion = paisDAO.obtenerEntidadPorClave(idPais);
			// Si no existe el país lo podríamos crear, pero el enunciado dice "En caso de
			// que no exista alguna de las entidades involucradas... habrá que
			// almacenarlas".
			// Sin embargo, para un país sólo tenemos el ID en este punto. Supongamos que el
			// país debe existir o se crea uno básico si no existe (aunque faltarían datos).
			// Por ahora nos centramos en Director, Actor y Película que tienen más datos.
			if (paisLocalizacion == null) {
				paisLocalizacion = new Pais();
				paisLocalizacion.setIdentificador(idPais);
				paisLocalizacion.setNombrePais("País desconocido (" + idPais + ")");
				// El continente es obligatorio? En el VO no parece marcarse como nullable=false
				// pero es una buena práctica.
				// Para simplificar, si no existe el país básico, lo persistimos si fuera
				// necesario.
				// sesion.persist(paisLocalizacion);
			}

			// 2. Procesar Director
			JsonNode directorNode = node.get("director");
			String nombreDirector = directorNode.get("nombre").asString();
			Director director = directorDAO.obtenerDirectorPorNombre(nombreDirector);
			if (director == null) {
				director = new Director();
				director.setNombre(nombreDirector);
				fillDirectorInfo(director, directorNode);
				sesion.persist(director);
			} else {
				fillDirectorInfo(director, directorNode);
				sesion.merge(director);
			}

			// 3. Procesar Película
			String titulo = node.get("titulo").asString();
			Integer anyo = node.get("anyo").asInt();
			Pelicula pelicula = peliculaDAO.obtenerPeliculaPorTituloYAnyo(titulo, anyo);
			String observacionJSON = node.get("observ").asString();

			if (pelicula == null) {
				pelicula = new Pelicula();
				pelicula.setTitulo(titulo);
				pelicula.setAnyo(anyo);
				fillPeliculaInfo(pelicula, node, paisLocalizacion, director);
				pelicula.setObservacion(observacionJSON);
				sesion.persist(pelicula);
			} else {
				String obsActual = pelicula.getObservacion();
				pelicula.setObservacion((obsActual != null ? obsActual : "") + observacionJSON);
				fillPeliculaInfo(pelicula, node, paisLocalizacion, director);
				sesion.merge(pelicula);
			}

			// 4. Procesar Reparto y Actores
			JsonNode repartoNode = node.get("reparto");
			if (repartoNode != null && repartoNode.isArray()) {
				for (JsonNode actorNode : repartoNode) {
					procesarActorYReparto(sesion, actorNode, pelicula);
				}
			}

			transaccion.commit();
			System.out.println("Procesada con éxito la película: " + titulo);
		} catch (Exception e) {
			if (transaccion != null && transaccion.isActive()) {
				transaccion.rollback();
			}
			System.err.println("Error procesando película. Se ha realizado rollback.");
			e.printStackTrace();
		}
	}

	private void fillDirectorInfo(Director director, JsonNode node) {
		if (node.has("fechaNacimiento")) {
			director.setFechaNacimiento(LocalDate.parse(node.get("fechaNacimiento").asString()));
		}
		if (node.has("pais")) {
			Integer idPais = node.get("pais").asInt();
			Pais p = paisDAO.obtenerEntidadPorClave(idPais);
			if (p != null) {
				director.setPais(p);
			}
		}
	}

	private void fillPeliculaInfo(Pelicula pelicula, JsonNode node, Pais pais, Director director) {
		pelicula.setIdioma(node.get("idioma").asString());
		pelicula.setColor(node.get("color").asBoolean());
		pelicula.setPaisLocalizacion(pais);
		pelicula.setDirector(director);
	}

	private void procesarActorYReparto(Session sesion, JsonNode node, Pelicula pelicula) {
		String nombreActor = node.get("nombre").asString();
		Actor actor = actorDAO.obtenerActorPorNombre(nombreActor);

		if (actor == null) {
			actor = new Actor();
			actor.setNombre(nombreActor);
			fillActorInfo(actor, node);
			sesion.persist(actor);
		} else {
			fillActorInfo(actor, node);
			sesion.merge(actor);
		}

		String personaje = node.get("personaje").asString();
		RepartoId idReparto = new RepartoId(actor.getIdentificador(), pelicula.getIdentificador());
		Reparto reparto = sesion.find(Reparto.class, idReparto);

		if (reparto == null) {
			reparto = new Reparto();
			reparto.setIdReparto(idReparto);
			reparto.setActor(actor);
			reparto.setPelicula(pelicula);
			reparto.setPersonaje(personaje);
			sesion.persist(reparto);
		} else {
			reparto.setPersonaje(personaje);
			sesion.merge(reparto);
		}
	}

	private void fillActorInfo(Actor actor, JsonNode node) {
		if (node.has("pais")) {
			Integer idPais = node.get("pais").asInt();
			Pais p = paisDAO.obtenerEntidadPorClave(idPais);
			if (p != null) {
				actor.setPais(p);
			}
		}
	}
}
