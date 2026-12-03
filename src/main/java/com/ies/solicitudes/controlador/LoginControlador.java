package com.ies.solicitudes.controlador;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.ies.solicitudes.config.UsuarioDetalles;
import com.ies.solicitudes.modelo.Usuario;


@Controller
public class LoginControlador {


	@GetMapping("/")
	public String inicio(@AuthenticationPrincipal UsuarioDetalles actual) {
		Usuario usuario = actual.getUsuario();
		if (usuario.tieneRol("ADMIN")) {
			return "redirect:/admin"; 
		}
		if (usuario.tieneRol("PERSONAL")) {
			return "redirect:/personal/bandeja";
		}
		return "redirect:/estudiante/solicitudes";
	}

	@GetMapping("/login")
	public String formularioLogin() {
		return "login";
	}

	@GetMapping("/acceso-denegado")
	public String accesoDenegado() {
		return "acceso-denegado";
	}
}
