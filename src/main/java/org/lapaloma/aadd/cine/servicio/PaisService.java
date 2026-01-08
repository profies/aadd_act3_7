package org.lapaloma.aadd.cine.servicio;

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

public class PaisService {
	public void borrarPaisYReferencias(Integer idPais) {
		Transaction transaccion = null;
		Session sesion = null;

		try {
			sesion = GestorSesionesHibernate.getCurrentSession();
			transaccion = sesion.beginTransaction();

			// Borrado de Repartos en que haya relaciones con un país (Actor, Película o
			// Director de la película)
			IRepartoDAO iRepartoDAO = new RepartoDaoHibernate();
			iRepartoDAO.borrarRepartoReferenciasPais(idPais);

			// Borrado de Actores que nacieron en un país
			IActorDAO iActorDAO = new ActorDaoHibernate();
			iActorDAO.borrarActoresReferenciasPais(idPais);

			// Borrado de Películas en que haya relaciones con un país (Localización
			// Película o Director de la película)
			IPeliculaDAO iPeliculaDAO = new PeliculaDaoHibernate();
			iPeliculaDAO.borrarPeliculasReferenciasPais(idPais);

			// Borrado de los directores cuyo país de nacimiento es en un país del
			// continente a borrar
			IDirectorDAO iDirectorDAO = new DirectorDaoHibernate();
			iDirectorDAO.borrarDirectoresReferenciasPais(idPais);

			// Borrado de los paises
			IPaisDAO iPaisDAO = new PaisDaoHibernate();
			iPaisDAO.borrarPais(idPais);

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
