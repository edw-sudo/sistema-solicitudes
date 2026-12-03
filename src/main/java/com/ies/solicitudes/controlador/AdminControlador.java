package com.ies.solicitudes.controlador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ies.solicitudes.config.UsuarioDetalles;
import com.ies.solicitudes.excepcion.ReglaNegocioException;
import com.ies.solicitudes.interfaceService.IPanelService;
import com.ies.solicitudes.interfaceService.IUsuarioService;
import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.Rol;
import com.ies.solicitudes.modelo.Usuario;

import jakarta.validation.Valid;

/**
 * Panel de inicio y gestión de usuarios (solo Administrador).
 * El acceso solo para ADMIN lo controla SeguridadConfig: /admin/** -> hasRole("ADMIN").
 */
@Controller
@RequestMapping("/admin")
public class AdminControlador {

	@Autowired
	private IPanelService panelService;

	@Autowired
	private IUsuarioService usuarioService;

	// ================================================================
	// PANEL DE INICIO CON INDICADORES
	// ================================================================

	@GetMapping
	public String panel(Model model) {
		model.addAttribute("total", panelService.totalSolicitudes());
		model.addAttribute("abiertas", panelService.solicitudesAbiertas());
		model.addAttribute("usuariosActivos", panelService.usuariosActivos());
		model.addAttribute("porEstado", panelService.solicitudesPorEstado());
		model.addAttribute("porArea", panelService.solicitudesPorArea());
		model.addAttribute("ultimas", panelService.ultimasSolicitudes());
		return "admin/panel";
	}

	// ================================================================
	// GESTIÓN DE USUARIOS
	// ================================================================

	// LISTAR
	@GetMapping("/usuarios")
	public String listarUsuarios(Model model) {
		model.addAttribute("usuarios", usuarioService.listar());
		return "admin/usuarios";
	}

	// FORMULARIO NUEVO
	@GetMapping("/usuarios/nuevo")
	public String nuevoUsuario(Model model) {
		Usuario usuario = new Usuario();
		usuario.setRol(new Rol());
		usuario.setArea(new Area());
		model.addAttribute("usuario", usuario);
		cargarListas(model);
		return "admin/usuario-form";
	}

	// FORMULARIO EDITAR
	@GetMapping("/usuarios/editar/{id}")
	public String editarUsuario(@PathVariable int id, Model model, RedirectAttributes flash) {
		try {
			Usuario usuario = usuarioService.buscarPorId(id);
			if (usuario.getArea() == null) {
				usuario.setArea(new Area()); // para que el select del formulario funcione
			}
			model.addAttribute("usuario", usuario);
			cargarListas(model);
			return "admin/usuario-form";
		} catch (ReglaNegocioException e) {
			flash.addFlashAttribute("error", e.getMessage());
			return "redirect:/admin/usuarios";
		}
	}

	// GUARDAR (registrar o actualizar)
	// La contraseña llega en un campo aparte ("clave") para no mostrar nunca el hash en el formulario.
	@PostMapping("/usuarios/guardar")
	public String guardarUsuario(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult result,
			@RequestParam(defaultValue = "") String clave,
			@AuthenticationPrincipal UsuarioDetalles actual, Model model, RedirectAttributes flash) {
		if (result.hasErrors()) {
			cargarListas(model);
			return "admin/usuario-form";
		}
		try {
			boolean esNuevo = (usuario.getId() == null);
			usuarioService.guardar(usuario, clave, actual.getUsuario().getId());
			flash.addFlashAttribute("exito", esNuevo ? "Usuario registrado correctamente."
					: "Usuario actualizado correctamente.");
			return "redirect:/admin/usuarios";
		} catch (ReglaNegocioException e) {
			model.addAttribute("error", e.getMessage());
			if (usuario.getArea() == null) {
				usuario.setArea(new Area());
			}
			cargarListas(model);
			return "admin/usuario-form";
		}
	}

	// ACTIVAR / DESACTIVAR (no se eliminan usuarios porque tienen solicitudes e historial)
	@PostMapping("/usuarios/estado/{id}")
	public String cambiarActivo(@PathVariable int id, @AuthenticationPrincipal UsuarioDetalles actual,
			RedirectAttributes flash) {
		try {
			Usuario usuario = usuarioService.cambiarActivo(id, actual.getUsuario().getId());
			flash.addFlashAttribute("exito", "Usuario " + usuario.getUsername()
					+ (usuario.isActivo() ? " activado." : " desactivado: ya no podrá iniciar sesión."));
		} catch (ReglaNegocioException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/usuarios";
	}

	private void cargarListas(Model model) {
		model.addAttribute("roles", usuarioService.listarRoles());
		model.addAttribute("areas", usuarioService.listarAreas());
	}
}
