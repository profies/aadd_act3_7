package org.lapaloma.aadd.cine.dao;

import java.util.List;

/**
 *
 * IOperacionesBasicas: Clase que realiza ....
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 14 dic 2025
 * 
 * 
 */

public interface IOperacionesDAOEntidad<T, ID> {
	T obtenerEntidadPorClave(ID clave);
	List<T> obtenerListaTodasEntidades();
	void crearEntidad(T entidad);
	void actualizarEntidad(T entidad);
	void borrarEntidadPorClave(ID clave);
}

