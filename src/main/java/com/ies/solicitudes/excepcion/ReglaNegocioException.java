package com.ies.solicitudes.excepcion;

/**
 * Error de una regla de negocio (por ejemplo: "no se puede eliminar un tipo en uso").
 * El controlador la captura y muestra el mensaje al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ReglaNegocioException(String mensaje) {
		super(mensaje);
	}
}
