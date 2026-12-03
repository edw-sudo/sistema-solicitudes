package com.ies.solicitudes.interfaceService;

import java.util.List;

import com.ies.solicitudes.modelo.EstadoSolicitud;
import com.ies.solicitudes.modelo.HistorialSolicitud;
import com.ies.solicitudes.modelo.Solicitud;
import com.ies.solicitudes.modelo.Usuario;

public interface ISolicitudService {

	// ----- Estudiante -----
	public Solicitud registrar(Solicitud solicitud, Usuario estudiante);

	public List<Solicitud> listarDelEstudiante(Usuario estudiante);

	public Solicitud buscarDelEstudiante(int id, Usuario estudiante);

	// ----- Personal administrativo -----
	public List<Solicitud> listarBandeja(Usuario personal, String codigoEstado);

	public Solicitud buscarParaPersonal(int id, Usuario personal);

	public List<EstadoSolicitud> estadosPermitidos(Solicitud solicitud);

	public void cambiarEstado(int idSolicitud, String codigoNuevoEstado, Integer idAreaDestino,
			String observacion, Usuario personal);

	// ----- Común -----
	public List<HistorialSolicitud> historial(Solicitud solicitud);

	public List<EstadoSolicitud> listarEstados();
}
