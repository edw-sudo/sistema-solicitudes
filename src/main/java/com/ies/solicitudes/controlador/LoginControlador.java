package com.ies.solicitudes.controlador;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.ies.solicitudes.config.UsuarioDetalles;
import com.ies.solicitudes.modelo.Usuario;

/**
 * Ahora Spring Security procesa el POST /login y el POST /logout.
 * Este controlador solo muestra la página de login y redirige a cada rol.
 */
@Controller
public class LoginControlador {

	/** Página de inicio de cada rol (después de iniciar sesión). */
	@GetMapping("/")
	public String inicio(@AuthenticationPrincipal UsuarioDetalles actual) {
		Usuario usuario = actual.getUsuario();
		if (usuario.tieneRol("ADMIN")) {
			return "redirect:/admin"; // panel de inicio con indicadores
		}
		if (usuario.tieneRol("PERSONAL")) {
			return "redirect:/personal/bandeja";
		}
		return "redirect:/estudiante/solicitudes";
	}

	/** Muestra nuestra página de login (el POST lo atiende Spring Security). */
	@GetMapping("/login")
	public String formularioLogin() {
		return "login";
	}

	/** Página que se muestra cuando alguien entra a una ruta de otro rol. */
	@GetMapping("/acceso-denegado")
	public String accesoDenegado() {
		return "acceso-denegado";
	}
}
