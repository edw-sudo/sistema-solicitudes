package com.ies.solicitudes.controlador;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Manejo global de errores: si ocurre algo inesperado (por ejemplo, MySQL apagado),
 * se muestra una página amigable en lugar de la pantalla de error de Spring.
 */
@ControllerAdvice
public class ManejadorErrores {

	@ExceptionHandler(NoResourceFoundException.class)
	public String noEncontrado(Model model) {
		model.addAttribute("mensaje", "La página que busca no existe.");
		return "error";
	}

	@ExceptionHandler(Exception.class)
	public String errorGeneral(Exception e, Model model) {
		e.printStackTrace(); // queda en la consola para revisar el detalle
		model.addAttribute("mensaje", "Ocurrió un error inesperado. Intente nuevamente o contacte al administrador.");
		return "error";
	}
}
