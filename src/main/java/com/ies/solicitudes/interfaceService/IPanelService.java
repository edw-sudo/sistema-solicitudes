package com.ies.solicitudes.interfaceService;

import java.util.List;
import java.util.Map;

import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.EstadoSolicitud;
import com.ies.solicitudes.modelo.Solicitud;


public interface IPanelService {

	public long totalSolicitudes();

	public long solicitudesAbiertas();

	public long usuariosActivos();

	public Map<EstadoSolicitud, Long> solicitudesPorEstado();

	public Map<Area, Long> solicitudesPorArea();

	public List<Solicitud> ultimasSolicitudes();
}
