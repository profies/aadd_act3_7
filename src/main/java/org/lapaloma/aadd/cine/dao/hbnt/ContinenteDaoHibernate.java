package org.lapaloma.aadd.cine.dao.hbnt;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.MutationQuery;
import org.hibernate.query.SelectionQuery;
import org.lapaloma.aadd.cine.dao.IContinenteDAO;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;
import org.lapaloma.aadd.cine.vo.Continente;

/**
 *
 * ContinenteDaoHibernate: Clase que implementa las operaciones del interfaz IOperacionesDAOEntidad
 * de Continente para Hibernate.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 14 dic 2025
 * 
 * 
 */

public class ContinenteDaoHibernate implements IContinenteDAO {

	@Override
	public Continente obtenerEntidadPorClave(String clave) {
		Continente continente = null;

		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {
			continente = sesion.find(Continente.class, clave);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return continente;
	}

	@Override
	public List<Continente> obtenerListaTodasEntidades() {
		List<Continente> listaContinentes = null;
		String sentenciaHQL = "SELECT c FROM Continente c";
		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {

			SelectionQuery<Continente> sentenciaConsulta = sesion.createSelectionQuery(sentenciaHQL, Continente.class);
			listaContinentes = sentenciaConsulta.getResultList();

		} catch (Exception e) {
			e.printStackTrace();
		}
		return listaContinentes;
	}

	@Override
	public void crearEntidad(Continente entidad) {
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
	public void actualizarEntidad(Continente entidad) {
		Transaction transaccion = null;
		Session sesion = null;
		
		try {
			sesion = GestorSesionesHibernate.getSession();
			transaccion = sesion.beginTransaction();

			if (!sesion.contains(entidad))
				sesion.merge(entidad);

			transaccion.commit();
		}  catch (Exception e) {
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
	public void borrarEntidadPorClave(String clave) {
		Transaction transaccion = null;
		Session sesion = null;
		
		try {
			sesion = GestorSesionesHibernate.getSession();
			transaccion = sesion.beginTransaction();

			Continente continente = sesion.find(Continente.class, clave);
			sesion.remove(continente);

			transaccion.commit();
		}  catch (Exception e) {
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
	public void borrarContinente(String codigo) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		String sentenciaBorradoContinenteHQL = "DELETE FROM Continente WHERE codigo= :codigo";
		MutationQuery sentenciaBorradoContinente = sesion.createMutationQuery(sentenciaBorradoContinenteHQL);
		sentenciaBorradoContinente.setParameter("codigo", codigo);
		sentenciaBorradoContinente.executeUpdate();
		
	}

}
