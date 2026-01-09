package org.lapaloma.aadd.cine.dao;

import org.lapaloma.aadd.cine.vo.Reparto;
import org.lapaloma.aadd.cine.vo.RepartoId;

public interface IRepartoDAO extends IOperacionesDAOEntidad<Reparto, RepartoId> {
	void borrarRepartoActor(Integer idActor) throws Exception;

	void borrarRepartoPelicula(Integer idPelicula) throws Exception;

	void borrarRepartoPeliculasDirector(Integer idDirector) throws Exception;

	void borrarRepartoReferenciasPais(Integer idPais) throws Exception;

	void borrarRepartoReferenciasContinente(String codigoContinente) throws Exception;
	
	void insertarReparto(Reparto reparto) throws Exception;
	
	void actualizarReparto(Reparto reparto) throws Exception;
}
