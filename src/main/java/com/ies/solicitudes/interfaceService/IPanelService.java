package com.ies.solicitudes.interfaceService;

import java.util.List;
import java.util.Map;

import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.EstadoSolicitud;
import com.ies.solicitudes.modelo.Solicitud;

/**
 * Indicadores del panel de inicio del administrador.
 */
public interface IPanelService {

	public long totalSolicitudes();

	/** Solicitudes que aún no terminan (ni Cerrada ni Anulada). */
	public long solicitudesAbiertas();

	public long usuariosActivos();

	/** Cantidad de solicitudes por estado, en el orden del ciclo de vida. */
	public Map<EstadoSolicitud, Long> solicitudesPorEstado();

	/** Cantidad de solicitudes por área. */
	public Map<Area, Long> solicitudesPorArea();

	/** Las 5 solicitudes más recientes de todas las áreas. */
	public List<Solicitud> ultimasSolicitudes();
}
