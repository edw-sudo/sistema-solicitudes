package com.ies.solicitudes.controlador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ies.solicitudes.config.UsuarioDetalles;
import com.ies.solicitudes.excepcion.ReglaNegocioException;
import com.ies.solicitudes.interfaceService.ISolicitudService;
import com.ies.solicitudes.interfaceService.ITipoSolicitudService;
import com.ies.solicitudes.modelo.Solicitud;
import com.ies.solicitudes.modelo.Usuario;


/**
 * Solo para el rol PERSONAL (lo controla SeguridadConfig).
 * El usuario que inició sesión llega con @AuthenticationPrincipal.
 */
@Controller
@RequestMapping("/personal")
public class PersonalControlador {

	@Autowired
	private ISolicitudService solicitudService;

	@Autowired
	private ITipoSolicitudService tipoService;

	// BANDEJA DEL ÁREA (con filtro opcional por estado)
	@GetMapping("/bandeja")
	public String bandeja(@RequestParam(required = false) String estado, @AuthenticationPrincipal UsuarioDetalles actual, Model model) {
		Usuario personal = actual.getUsuario();
		model.addAttribute("area", personal.getArea()); // área del usuario que inició sesión
		model.addAttribute("solicitudes", solicitudService.listarBandeja(personal, estado));
		model.addAttribute("estados", solicitudService.listarEstados());
		model.addAttribute("estadoFiltro", estado);
		return "personal/bandeja";
	}

	// GESTIONAR UNA SOLICITUD
	@GetMapping("/solicitudes/{id}")
	public String gestionar(@PathVariable int id, @AuthenticationPrincipal UsuarioDetalles actual, Model model, RedirectAttributes flash) {
		Usuario personal = actual.getUsuario();
		try {
			Solicitud solicitud = solicitudService.buscarParaPersonal(id, personal);
			model.addAttribute("solicitud", solicitud);
			model.addAttribute("historial", solicitudService.historial(solicitud));
			model.addAttribute("estadosPermitidos", solicitudService.estadosPermitidos(solicitud));
			model.addAttribute("areas", tipoService.listarAreas());
			return "personal/gestionar";
		} catch (ReglaNegocioException e) {
			flash.addFlashAttribute("error", e.getMessage());
			return "redirect:/personal/bandeja";
		}
	}

	// CAMBIAR ESTADO / DERIVAR / CERRAR / ANULAR
	@PostMapping("/solicitudes/{id}/estado")
	public String cambiarEstado(@PathVariable int id,
			@RequestParam(required = false) String nuevoEstado,
			@RequestParam(required = false) Integer idArea,
			@RequestParam(required = false) String observacion,
			@AuthenticationPrincipal UsuarioDetalles actual, RedirectAttributes flash) {
		Usuario personal = actual.getUsuario();
		try {
			solicitudService.cambiarEstado(id, nuevoEstado, idArea, observacion, personal);
			flash.addFlashAttribute("exito", "La solicitud se actualizó correctamente.");
		} catch (ReglaNegocioException e) {
			flash.addFlashAttribute("error", e.getMessage());
			flash.addFlashAttribute("observacion", observacion);
		}
		return "redirect:/personal/solicitudes/" + id;
	}
}
