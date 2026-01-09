package org.lapaloma.aadd.cine.dao.hbnt;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.MutationQuery;
import org.hibernate.query.SelectionQuery;
import org.lapaloma.aadd.cine.dao.IDirectorDAO;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;
import org.lapaloma.aadd.cine.vo.Director;

/**
 *
 * DirectorDAO: Clase que implementa las operaciones del interfaz
 * IOperacionesDAOEntidad de Director para Hibernate.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 14 dic 2025
 * 
 * 
 */

public class DirectorDaoHibernate implements IDirectorDAO {

	@Override
	public Director obtenerEntidadPorClave(Integer clave) {
		Director director = null;

		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {
			director = sesion.find(Director.class, clave);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return director;
	}

	@Override
	public List<Director> obtenerListaTodasEntidades() {
		List<Director> listaDirectores = null;
		String sentenciaHQL = "SELECT d FROM Director d";
		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {

			SelectionQuery<Director> sentenciaConsulta = sesion.createSelectionQuery(sentenciaHQL, Director.class);
			listaDirectores = sentenciaConsulta.getResultList();

		} catch (Exception e) {
			e.printStackTrace();
		}
		return listaDirectores;
	}

	@Override
	public void crearEntidad(Director entidad) {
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
	public void actualizarEntidad(Director entidad) {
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

			Director director = sesion.find(Director.class, clave);
			sesion.remove(director);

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
	public void borrarDirector(Integer identificador) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		String sentenciaBorradoDirectoresHQL = "DELETE FROM Director d WHERE d.identificador = :identificador";
		MutationQuery senteciaBorradoDirectores = sesion.createMutationQuery(sentenciaBorradoDirectoresHQL);
		senteciaBorradoDirectores.setParameter("identificador", identificador);
		senteciaBorradoDirectores.executeUpdate();
	}

	@Override
	public void borrarDirectoresReferenciasPais(Integer idPais) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de los directores cuyo país de nacimiento es en un país del
		// continente a borrar
		String sentenciaBorradoDirectoresPaisHQL = "DELETE FROM Director d WHERE d.pais.identificador = :identificador";
		MutationQuery senteciaBorradoDirectoresPais = sesion.createMutationQuery(sentenciaBorradoDirectoresPaisHQL);
		senteciaBorradoDirectoresPais.setParameter("identificador", idPais);
		senteciaBorradoDirectoresPais.executeUpdate();

	}

	@Override
	public void borrarDirectoresReferenciasContinente(String codigoContinente) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de los directores cuyo país de nacimiento es en un país del
		// continente a borrar
		String sentenciaBorradoDirectoresPaisHQL = "DELETE FROM Director d WHERE d.pais.continente.codigo = :codigo";
		MutationQuery senteciaBorradoDirectoresPais = sesion.createMutationQuery(sentenciaBorradoDirectoresPaisHQL);
		senteciaBorradoDirectoresPais.setParameter("codigo", codigoContinente);
		senteciaBorradoDirectoresPais.executeUpdate();
	}

	@Override
	public Director obtenerDirectorPorNombre(String nombre) {
		Director director = null;
		String sentenciaHQL = "SELECT d FROM Director d WHERE d.nombre = :nombre";
		try (Session sesion = GestorSesionesHibernate.getSession();) {
			SelectionQuery<Director> sentenciaConsulta = sesion.createSelectionQuery(sentenciaHQL, Director.class);
			sentenciaConsulta.setParameter("nombre", nombre);
			director = sentenciaConsulta.getSingleResultOrNull();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return director;
	}

	@Override
	public void actualizarDirector(Director director) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();
		sesion.merge(director);		
	}

	@Override
	public void insertarDirector(Director director) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();
		sesion.persist(director);		
	}

}
