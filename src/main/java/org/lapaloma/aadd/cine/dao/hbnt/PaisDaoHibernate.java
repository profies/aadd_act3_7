package org.lapaloma.aadd.cine.dao.hbnt;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.MutationQuery;
import org.hibernate.query.SelectionQuery;
import org.lapaloma.aadd.cine.dao.IPaisDAO;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;
import org.lapaloma.aadd.cine.vo.Pais;

/**
 *
 * PaisDaoHibernate: Clase que implementa las operaciones del interfaz
 * IOperacionesDAOEntidad de Pais para Hibernate.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 14 dic 2025
 * 
 * 
 */

public class PaisDaoHibernate implements IPaisDAO {

	@Override
	public Pais obtenerEntidadPorClave(Integer clave) {
		Pais pais = null;

		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {
			pais = sesion.find(Pais.class, clave);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return pais;
	}

	@Override
	public List<Pais> obtenerListaTodasEntidades() {
		List<Pais> listaPaises = null;
		String sentenciaHQL = "SELECT p FROM Pais p";
		// try con recursos "cerrables": Session
		try (Session sesion = GestorSesionesHibernate.getSession();) {

			SelectionQuery<Pais> sentenciaConsulta = sesion.createSelectionQuery(sentenciaHQL, Pais.class);
			listaPaises = sentenciaConsulta.getResultList();

		} catch (Exception e) {
			e.printStackTrace();
		}
		return listaPaises;

	}

	@Override
	public void crearEntidad(Pais entidad) {
		Transaction transaccion = null;
		Session sesion = null;
		
		try {
			sesion = GestorSesionesHibernate.getSession();
			transaccion = sesion.beginTransaction();
	
			sesion.persist(entidad);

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
	public void actualizarEntidad(Pais entidad) {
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
	public void borrarEntidadPorClave(Integer clave) {
		Transaction transaccion = null;
		Session sesion = null;
		
		try {
			sesion = GestorSesionesHibernate.getSession();
			transaccion = sesion.beginTransaction();

			Pais pais = sesion.find(Pais.class, clave);
			sesion.remove(pais);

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
	public void borrarPais(Integer identificador) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de los países del continente a borrar
		String sentenciaBorradoPaiseesHQL = "DELETE FROM Pais p WHERE p.identificador = :identificador";
		MutationQuery senteciaBorradoPaises = sesion.createMutationQuery(sentenciaBorradoPaiseesHQL);
		senteciaBorradoPaises.setParameter("identificador", identificador);
		senteciaBorradoPaises.executeUpdate();

	}

	@Override
	public void borrarPaisesContinente(String codigoContinente) throws Exception {
		Session sesion = GestorSesionesHibernate.getCurrentSession();

		// Borrado de los países del continente a borrar
		String sentenciaBorradoPaiseesHQL = "DELETE FROM Pais p WHERE p.continente.codigo = :codigo";
		MutationQuery senteciaBorradoPaises = sesion.createMutationQuery(sentenciaBorradoPaiseesHQL);
		senteciaBorradoPaises.setParameter("codigo", codigoContinente);
		senteciaBorradoPaises.executeUpdate();

	}
}
