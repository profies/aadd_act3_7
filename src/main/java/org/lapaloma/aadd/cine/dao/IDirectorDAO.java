package org.lapaloma.aadd.cine.dao;

import org.lapaloma.aadd.cine.vo.Director;

public interface IDirectorDAO extends IOperacionesDAOEntidad<Director, Integer> {
	void borrarDirector(Integer identificador) throws Exception;

	void borrarDirectoresReferenciasPais(Integer idPais) throws Exception;

	void borrarDirectoresReferenciasContinente(String codigoContinente) throws Exception;

	Director obtenerDirectorPorNombre(String nombre);
	
	void actualizarDirector(Director director) throws Exception;
	
	void insertarDirector(Director director) throws Exception;
}
