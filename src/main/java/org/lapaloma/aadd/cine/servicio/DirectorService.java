package org.lapaloma.aadd.cine.servicio;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.lapaloma.aadd.cine.dao.IDirectorDAO;
import org.lapaloma.aadd.cine.dao.IPeliculaDAO;
import org.lapaloma.aadd.cine.dao.IRepartoDAO;
import org.lapaloma.aadd.cine.dao.hbnt.DirectorDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.PeliculaDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.RepartoDaoHibernate;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;

public class DirectorService {
	public void borrarDirectorYReferencias(Integer idDirector) {
		Transaction transaccion = null;
		Session sesion = null;

		try {
			sesion = GestorSesionesHibernate.getCurrentSession();
			transaccion = sesion.beginTransaction();

			// Borrado de Repartos de un Actor
			IRepartoDAO iRepartoDAO = new RepartoDaoHibernate();
			iRepartoDAO.borrarRepartoPeliculasDirector(idDirector);

			// Borrado de Películas de un Director
			IPeliculaDAO iPeliculaDAO = new PeliculaDaoHibernate();
			iPeliculaDAO.borrarPeliculasDirector(idDirector);

			// Borrado del director
			IDirectorDAO iDirectorDAO = new DirectorDaoHibernate();
			iDirectorDAO.borrarDirector(idDirector);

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
