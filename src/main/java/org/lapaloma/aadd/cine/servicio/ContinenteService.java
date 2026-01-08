package org.lapaloma.aadd.cine.servicio;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.lapaloma.aadd.cine.dao.IActorDAO;
import org.lapaloma.aadd.cine.dao.IContinenteDAO;
import org.lapaloma.aadd.cine.dao.IDirectorDAO;
import org.lapaloma.aadd.cine.dao.IPaisDAO;
import org.lapaloma.aadd.cine.dao.IPeliculaDAO;
import org.lapaloma.aadd.cine.dao.IRepartoDAO;
import org.lapaloma.aadd.cine.dao.hbnt.ActorDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.ContinenteDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.DirectorDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.PaisDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.PeliculaDaoHibernate;
import org.lapaloma.aadd.cine.dao.hbnt.RepartoDaoHibernate;
import org.lapaloma.aadd.cine.gestores.GestorSesionesHibernate;

public class ContinenteService {
	public void borrarContinenteYReferencias(String codigoContinente) {
		Transaction transaccion = null;
		Session sesion = null;
		try {
			sesion = GestorSesionesHibernate.getCurrentSession();
			transaccion = sesion.beginTransaction();

			// Borrado de Repartos en que haya relaciones con un Continente (Actor, Película
			// o Director de la película)
			IRepartoDAO iRepartoDAO = new RepartoDaoHibernate();
			iRepartoDAO.borrarRepartoReferenciasContinente(codigoContinente);

			// Borrado de Actores que nacieron en un país del continente a borrar
			IActorDAO iActorDAO = new ActorDaoHibernate();
			iActorDAO.borrarActoresReferenciasContinente(codigoContinente);

			// Borrado de Películas en que haya relaciones con un país (Localización
			// Película o Director de la película)
			IPeliculaDAO iPeliculaDAO = new PeliculaDaoHibernate();
			iPeliculaDAO.borrarPeliculasReferenciasContinente(codigoContinente);

			// Borrado de los directores cuyo país de nacimiento es en un país del
			// continente a borrar
			IDirectorDAO iDirectorDAO = new DirectorDaoHibernate();
			iDirectorDAO.borrarDirectoresReferenciasContinente(codigoContinente);

			// Borrado de los paises del continente
			IPaisDAO iPaisDAO = new PaisDaoHibernate();
			iPaisDAO.borrarPaisesContinente(codigoContinente);

			// Borrado del continente
			IContinenteDAO iContinenteDAO = new ContinenteDaoHibernate();
			iContinenteDAO.borrarContinente(codigoContinente);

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
