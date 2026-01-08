package org.lapaloma.aadd.cine.servicio;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.lapaloma.aadd.cine.dao.IPeliculaDAO;
import org.lapaloma.aadd.cine.dao.IRepartoDAO;
import org.lapaloma.aadd.cine.dao.hbnt.PeliculaDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.RepartoDaoHibernate;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;

public class PeliculaService {
	public void borrarPeliculaYReferencias(Integer idPelicula) {
		Transaction transaccion = null;
		Session sesion = null;

		try {
			sesion = GestorSesionesHibernate.getCurrentSession();
			transaccion = sesion.beginTransaction();

			// Borrado de Repartos de una Película
			IRepartoDAO iRepartoDAO = new RepartoDaoHibernate();
			iRepartoDAO.borrarRepartoPelicula(idPelicula);

			// Borrado de Actor
			IPeliculaDAO iPeliculaDAO = new PeliculaDaoHibernate();
			iPeliculaDAO.borrarPelicula(idPelicula);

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
}
