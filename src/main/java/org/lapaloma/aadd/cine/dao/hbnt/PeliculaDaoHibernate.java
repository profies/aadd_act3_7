package org.lapaloma.aadd.cine.dao.hbnt;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.MutationQuery;
import org.hibernate.query.SelectionQuery;
import org.lapaloma.aadd.cine.dao.IPeliculaDAO;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;
import org.lapaloma.aadd.cine.vo.Actor;
import org.lapaloma.aadd.cine.vo.Pelicula;

/**
 *
 * PeliculaDAO: Clase que implementa las operaciones del interfaz
 * IOperacionesDAOEntidad de Pelicula para Hibernate.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 14 dic 2025
 * 
 * 
 */

public class PeliculaDaoHibernate implements IPeliculaDAO {

	@Override
	public Pelicula obtenerEntidadPorClave(Integer clave) {
		Pelicula pelicula = null;

		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {
			pelicula = sesion.find(Pelicula.class, clave);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return pelicula;
	}

	@Override
	public List<Pelicula> obtenerListaTodasEntidades() {
		List<Pelicula> listaPeliculas = null;
		String sentenciaHQL = "SELECT d FROM Pelicula d";
		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {

			SelectionQuery<Pelicula> sentenciaConsulta = sesion.createSelectionQuery(sentenciaHQL, Pelicula.class);
			listaPeliculas = sentenciaConsulta.getResultList();

		} catch (Exception e) {
			e.printStackTrace();
		}
		return listaPeliculas;
	}

	@Override
	public void crearEntidad(Pelicula entidad) {
		Transaction transaccion = null;
		Session sesion = null;

		try {
			sesion = GestorSesionesHibernate.getSession();
			transaccion = sesion.beginTransaction();

			sesion.persist(entidad);

			transaccion.commit();
		} catch (Exception e) {
			if (transaccion != null && transaccion.isActive()) {
				transaccion.rollback();
			}
			e.printStackTrace();
		} finally {
			if (sesion != null) {
				sesion.close();
			}
		}
	}

	@Override
	public void actualizarEntidad(Pelicula entidad) {
		Transaction transaccion = null;
		Session sesion = null;

		try {
			sesion = GestorSesionesHibernate.getSession();
			transaccion = sesion.beginTransaction();

			if (!sesion.contains(entidad))
				sesion.merge(entidad);

			transaccion.commit();
		} catch (Exception e) {
			if (transaccion != null && transaccion.isActive()) {
				transaccion.rollback();
			}
			e.printStackTrace();
		} finally {
			if (sesion != null) {
				sesion.close();
			}
		}
	}

	@Override
	public void borrarEntidadPorClave(Integer clave) {
		Transaction transaccion = null;
		Session sesion = null;

		try {
			sesion = GestorSesionesHibernate.getSession();
			transaccion = sesion.beginTransaction();

			// Borrado de Actor
			Actor actor = sesion.find(Actor.class, clave);
			sesion.remove(actor);

			transaccion.commit();
		} catch (Exception e) {
			if (transaccion != null && transaccion.isActive()) {
				transaccion.rollback();
			}
			e.printStackTrace();
		} finally {
			if (sesion != null) {
				sesion.close();
			}
		}
	}

	@Override
	public void borrarPelicula(Integer identificador) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de Películas de una Película
		String sentenciaBorradoPeliculasHQL = "DELETE FROM Pelicula p WHERE identificador = :identificador";
		MutationQuery senteciaBorradoPeliculas = sesion.createMutationQuery(sentenciaBorradoPeliculasHQL);
		senteciaBorradoPeliculas.setParameter("identificador", identificador);
		senteciaBorradoPeliculas.executeUpdate();
	}

	@Override
	public void borrarPeliculasDirector(Integer idDirector) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de Películas de un director
		String sentenciaBorradoPeliculasHQL = "DELETE FROM Pelicula p WHERE p.director.identificador = :identificador";
		MutationQuery senteciaBorradoPeliculas = sesion.createMutationQuery(sentenciaBorradoPeliculasHQL);
		senteciaBorradoPeliculas.setParameter("identificador", idDirector);
		senteciaBorradoPeliculas.executeUpdate();
	}

	@Override
	public void borrarPeliculasReferenciasPais(Integer idPais) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de las películas cuyo país de Loclaización nacimiento es en un país
		// del continente
		// a borrar
		String sentenciaBorradoPeliculasPaisHQL = """
				DELETE FROM Pelicula p
				WHERE (p.paisLocalizacion.identificador = :identificador
						OR p.director.pais.identificador = :identificador)
				""";
		MutationQuery senteciaBorradoRepartosPeliculasPais = sesion
				.createMutationQuery(sentenciaBorradoPeliculasPaisHQL);
		senteciaBorradoRepartosPeliculasPais.setParameter("identificador", idPais);
		senteciaBorradoRepartosPeliculasPais.executeUpdate();

	}

	@Override
	public void borrarPeliculasReferenciasContinente(String codigoContinente) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de las Películas cuyo país de nacimiento es en un país del continente
		// a borrar
		String sentenciaBorradoPeliculasPaisHQL = """
				DELETE FROM Pelicula p WHERE (p.paisLocalizacion.continente.codigo = :codigo
											  OR p.director.pais.continente.codigo = :codigo)
				""";
		MutationQuery senteciaBorradoRepartosPeliculasPais = sesion
				.createMutationQuery(sentenciaBorradoPeliculasPaisHQL);
		senteciaBorradoRepartosPeliculasPais.setParameter("codigo", codigoContinente);
		senteciaBorradoRepartosPeliculasPais.executeUpdate();
	}

	@Override
	public Pelicula obtenerPeliculaPorTitulo(String titulo) {
		Pelicula pelicula = null;
		String sentenciaHQL = "SELECT p FROM Pelicula p WHERE p.titulo = :titulo";
		try (Session sesion = GestorSesionesHibernate.getSession();) {
			SelectionQuery<Pelicula> sentenciaConsulta = sesion.createSelectionQuery(sentenciaHQL, Pelicula.class);
			sentenciaConsulta.setParameter("titulo", titulo);
			pelicula = sentenciaConsulta.getSingleResultOrNull();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return pelicula;
	}

	@Override
	public void actualizarPelicula(Pelicula pelicula) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();
		sesion.merge(pelicula);			
	}

	@Override
	public void insertarPelicula(Pelicula pelicula) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();
		sesion.persist(pelicula);			
	}

}
