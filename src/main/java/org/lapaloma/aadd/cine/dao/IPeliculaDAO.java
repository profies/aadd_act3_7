package org.lapaloma.aadd.cine.dao;

import org.lapaloma.aadd.cine.vo.Pelicula;

public interface IPeliculaDAO extends IOperacionesDAOEntidad<Pelicula, Integer> {
	void borrarPelicula(Integer identificador) throws Exception;

	void borrarPeliculasDirector(Integer idDirector) throws Exception;

	void borrarPeliculasReferenciasPais(Integer idPais) throws Exception;

	void borrarPeliculasReferenciasContinente(String codigoContinente) throws Exception;

	Pelicula obtenerPeliculaPorTituloYAnyo(String titulo, Integer anyo);
}
