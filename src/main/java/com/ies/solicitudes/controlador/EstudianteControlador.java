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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ies.solicitudes.config.UsuarioDetalles;
import com.ies.solicitudes.excepcion.ReglaNegocioException;
import com.ies.solicitudes.interfaceService.ISolicitudService;
import com.ies.solicitudes.interfaceService.ITipoSolicitudService;
import com.ies.solicitudes.modelo.Solicitud;
import com.ies.solicitudes.modelo.TipoSolicitud;
import com.ies.solicitudes.modelo.Usuario;

import jakarta.validation.Valid;

/**
 * Solo para el rol ESTUDIANTE (lo controla SeguridadConfig).
 * El usuario que inició sesión llega con @AuthenticationPrincipal.
 */
@Controller
@RequestMapping("/estudiante")
public class EstudianteControlador {

	@Autowired
	private ISolicitudService solicitudService;

	@Autowired
	private ITipoSolicitudService tipoService;

	// MIS SOLICITUDES
	@GetMapping("/solicitudes")
	public String misSolicitudes(@AuthenticationPrincipal UsuarioDetalles actual, Model model) {
		Usuario estudiante = actual.getUsuario();
		model.addAttribute("solicitudes", solicitudService.listarDelEstudiante(estudiante));
		return "estudiante/mis-solicitudes";
	}

	// FORMULARIO NUEVA SOLICITUD
	@GetMapping("/nueva")
	public String nueva(Model model) {
		Solicitud solicitud = new Solicitud();
		solicitud.setTipo(new TipoSolicitud());
		model.addAttribute("solicitud", solicitud);
		model.addAttribute("tipos", tipoService.listarActivos());
		return "estudiante/nueva-solicitud";
	}

	// REGISTRAR SOLICITUD
	@PostMapping("/nueva")
	public String registrar(@Valid @ModelAttribute("solicitud") Solicitud solicitud, BindingResult result,
			@AuthenticationPrincipal UsuarioDetalles actual, Model model, RedirectAttributes flash) {
		Usuario estudiante = actual.getUsuario();
		if (result.hasErrors()) {
			model.addAttribute("tipos", tipoService.listarActivos());
			return "estudiante/nueva-solicitud";
		}
		try {
			Solicitud guardada = solicitudService.registrar(solicitud, estudiante);
			flash.addFlashAttribute("exito", "Solicitud registrada. Su código de seguimiento es "
					+ guardada.getCodigoSeguimiento() + ".");
			return "redirect:/estudiante/solicitudes/" + guardada.getId();
		} catch (ReglaNegocioException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("tipos", tipoService.listarActivos());
			return "estudiante/nueva-solicitud";
		}
	}

	// DETALLE Y SEGUIMIENTO
	@GetMapping("/solicitudes/{id}")
	public String detalle(@PathVariable int id, @AuthenticationPrincipal UsuarioDetalles actual, Model model, RedirectAttributes flash) {
		Usuario estudiante = actual.getUsuario();
		try {
			Solicitud solicitud = solicitudService.buscarDelEstudiante(id, estudiante);
			model.addAttribute("solicitud", solicitud);
			model.addAttribute("historial", solicitudService.historial(solicitud));
			return "estudiante/detalle";
		} catch (ReglaNegocioException e) {
			flash.addFlashAttribute("error", e.getMessage());
			return "redirect:/estudiante/solicitudes";
		}
	}
}
