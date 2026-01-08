package org.lapaloma.aadd.cine.dao;

import org.lapaloma.aadd.cine.vo.Actor;

public interface IActorDAO extends IOperacionesDAOEntidad<Actor, Integer> {
	void borrarActor(Integer identificador) throws Exception;

	void borrarActoresReferenciasPais(Integer idPais) throws Exception;

	void borrarActoresReferenciasContinente(String codigoContinente) throws Exception;

	Actor obtenerActorPorNombre(String nombre);
}
