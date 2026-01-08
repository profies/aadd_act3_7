package org.lapaloma.aadd.cine.dao;

import org.lapaloma.aadd.cine.vo.Continente;

public interface IContinenteDAO extends IOperacionesDAOEntidad<Continente, String> {
	void borrarContinente(String codigo) throws Exception;
}
