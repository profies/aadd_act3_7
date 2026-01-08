package org.lapaloma.aadd.cine.dao;

import org.lapaloma.aadd.cine.vo.Pais;

public interface IPaisDAO extends IOperacionesDAOEntidad<Pais, Integer> {
	void borrarPais(Integer identificador) throws Exception;
	void borrarPaisesContinente(String codigoContinente)   throws Exception;
}
