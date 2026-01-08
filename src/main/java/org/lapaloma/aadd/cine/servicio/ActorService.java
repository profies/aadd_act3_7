package org.lapaloma.aadd.cine.servicio;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.lapaloma.aadd.cine.dao.IActorDAO;
import org.lapaloma.aadd.cine.dao.IRepartoDAO;
import org.lapaloma.aadd.cine.dao.hbnt.ActorDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.RepartoDaoHibernate;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;

public class ActorService {
	public void borrarActorYReferencias(Integer idActor) {
		Transaction transaccion = null;
		Session sesion = null;

		try {
			sesion = GestorSesionesHibernate.getCurrentSession();
			transaccion = sesion.beginTransaction();

			// Borrado de Repartos de un Actor
			IRepartoDAO iRepartoDAO = new RepartoDaoHibernate();
			iRepartoDAO.borrarRepartoActor(idActor);

			// Borrado de Actor
			IActorDAO iActorDAO = new ActorDaoHibernate();
			iActorDAO.borrarActor(idActor);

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
