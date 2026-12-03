package com.ies.solicitudes.controlador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ies.solicitudes.excepcion.ReglaNegocioException;
import com.ies.solicitudes.interfaceService.ITipoSolicitudService;
import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.TipoSolicitud;

import jakarta.validation.Valid;

/**
 * CRUD de Tipos de solicitud (solo Administrador).
 * El acceso solo para ADMIN lo controla SeguridadConfig: /admin/** -> hasRole("ADMIN").
 * Listar, nuevo, editar, guardar y eliminar.
 */
@Controller
@RequestMapping("/admin/tipos")
public class TipoSolicitudControlador {

	@Autowired
	private ITipoSolicitudService service;

	// LISTAR
	@GetMapping
	public String listar(Model model) {
		model.addAttribute("tipos", service.listar());
		return "admin/tipos";
	}

	// FORMULARIO NUEVO
	@GetMapping("/nuevo")
	public String nuevo(Model model) {
		TipoSolicitud tipo = new TipoSolicitud();
		tipo.setArea(new Area());
		model.addAttribute("tipo", tipo);
		model.addAttribute("areas", service.listarAreas());
		return "admin/tipo-form";
	}

	// FORMULARIO EDITAR
	@GetMapping("/editar/{id}")
	public String editar(@PathVariable int id, Model model, RedirectAttributes flash) {
		try {
			model.addAttribute("tipo", service.buscarPorId(id));
			model.addAttribute("areas", service.listarAreas());
			return "admin/tipo-form";
		} catch (ReglaNegocioException e) {
			flash.addFlashAttribute("error", e.getMessage());
			return "redirect:/admin/tipos";
		}
	}

	// GUARDAR (registrar o actualizar)
	@PostMapping("/guardar")
	public String guardar(@Valid @ModelAttribute("tipo") TipoSolicitud tipo, BindingResult result,
			Model model, RedirectAttributes flash) {
		// Errores de @NotBlank / @Size: se vuelve al formulario mostrando los mensajes
		if (result.hasErrors()) {
			model.addAttribute("areas", service.listarAreas());
			return "admin/tipo-form";
		}
		try {
			boolean esNuevo = (tipo.getId() == null);
			service.guardar(tipo);
			flash.addFlashAttribute("exito", esNuevo ? "Tipo de solicitud registrado correctamente."
					: "Tipo de solicitud actualizado correctamente.");
			return "redirect:/admin/tipos";
		} catch (ReglaNegocioException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("areas", service.listarAreas());
			return "admin/tipo-form";
		}
	}

	// ELIMINAR
	@PostMapping("/eliminar/{id}")
	public String eliminar(@PathVariable int id, RedirectAttributes flash) {
		try {
			service.eliminar(id);
			flash.addFlashAttribute("exito", "Tipo de solicitud eliminado correctamente.");
		} catch (ReglaNegocioException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/tipos";
	}
}
