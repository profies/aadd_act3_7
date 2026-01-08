package org.lapaloma.aadd.cine.gestores;

import java.io.IOException;
import java.util.Properties;

/**
 *
 * GestorConfiguracion: Clase que se encarga de gestionar la configuración de
 * los ficheros.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 10 oct 2025
 * 
 * 
 */

public class GestorFicheroConfiguracion {
	private final static String RUTA_FICHERO_CONFIGURACION = "conf.properties";
	private static Properties propiedades = null;

	private GestorFicheroConfiguracion() {
		// Constructor privado para evitar instanciación
	}

	// Bloque estático que se ejecuta una única vez al cargar la clase
	static {
		cargarPropiedadesFichero();
	}

	private static void cargarPropiedadesFichero() {
		propiedades = new Properties();
		try {
			propiedades
					.load(GestorFicheroConfiguracion.class.getClassLoader()
							.getResourceAsStream(RUTA_FICHERO_CONFIGURACION));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public static String getValorfromClave(String clave) {
		return propiedades.getProperty(clave);
	}
}
