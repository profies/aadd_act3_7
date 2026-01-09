package org.lapaloma.aadd.cine.dao.hbnt;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.MutationQuery;
import org.hibernate.query.SelectionQuery;
import org.lapaloma.aadd.cine.dao.IActorDAO;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;
import org.lapaloma.aadd.cine.vo.Actor;

/**
 *
 * ActorDaoHibernate: Clase que implementa las operaciones del interfaz
 * IOperacionesDAOEntidad de Actor para Hibernate.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 14 dic 2025
 * 
 * 
 */

public class ActorDaoHibernate implements IActorDAO {

	@Override
	public Actor obtenerEntidadPorClave(Integer clave) {
		Actor actor = null;

		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {
			actor = sesion.find(Actor.class, clave);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return actor;
	}

	@Override
	public List<Actor> obtenerListaTodasEntidades() {
		List<Actor> listaActores = null;
		String sentenciaHQL = "SELECT a FROM Actor a";
		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {

			SelectionQuery<Actor> sentenciaConsulta = sesion.createSelectionQuery(sentenciaHQL, Actor.class);
			listaActores = sentenciaConsulta.getResultList();

		} catch (Exception e) {
			e.printStackTrace();
		}
		return listaActores;
	}

	@Override
	public void crearEntidad(Actor entidad) {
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
	public void actualizarEntidad(Actor entidad) {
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
	public void borrarActor(Integer identificador) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de Actor
		String sentenciaBorradoActorHQL = "DELETE FROM Actor a WHERE a.identificador = :identificador";
		MutationQuery senteciaBorradoActor = sesion.createMutationQuery(sentenciaBorradoActorHQL);
		senteciaBorradoActor.setParameter("identificador", identificador);
		senteciaBorradoActor.executeUpdate();
	}

	@Override
	public void borrarActoresReferenciasPais(Integer idPais) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de los actores cuyo país de nacimiento es en el país a borrar
		String sentenciaBorradoActorPaisHQL = "DELETE FROM Actor a WHERE a.pais.identificador = :identificador";
		MutationQuery senteciaBorradoActoresPais = sesion.createMutationQuery(sentenciaBorradoActorPaisHQL);
		senteciaBorradoActoresPais.setParameter("identificador", idPais);
		senteciaBorradoActoresPais.executeUpdate();

	}

	@Override
	public void borrarActoresReferenciasContinente(String codigoContinente) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de los actores cuyo país de nacimiento es en un país del continente a
		// borrar
		String sentenciaBorradoActorPaisHQL = "DELETE FROM Actor a WHERE a.pais.continente.codigo = :codigo";
		MutationQuery senteciaBorradoActoresPais = sesion.createMutationQuery(sentenciaBorradoActorPaisHQL);
		senteciaBorradoActoresPais.setParameter("codigo", codigoContinente);
		senteciaBorradoActoresPais.executeUpdate();
	}

	@Override
	public Actor obtenerActorPorNombre(String nombre) {
		Actor actor = null;
		String sentenciaHQL = "SELECT a FROM Actor a WHERE a.nombre = :nombre";
		try (Session sesion = GestorSesionesHibernate.getSession();) {
			SelectionQuery<Actor> sentenciaConsulta = sesion.createSelectionQuery(sentenciaHQL, Actor.class);
			sentenciaConsulta.setParameter("nombre", nombre);
			actor = sentenciaConsulta.getSingleResultOrNull();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return actor;
	}

	@Override
	public void actualizarActor(Actor actor) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();
		sesion.merge(actor);
	}

	@Override
	public void insertarActor(Actor actor) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();
		sesion.persist(actor);
	}

}
