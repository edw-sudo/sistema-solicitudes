package com.ies.solicitudes.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ies.solicitudes.interfaceService.IPanelService;
import com.ies.solicitudes.interfaces.IArea;
import com.ies.solicitudes.interfaces.IEstadoSolicitud;
import com.ies.solicitudes.interfaces.ISolicitud;
import com.ies.solicitudes.interfaces.IUsuario;
import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.EstadoSolicitud;
import com.ies.solicitudes.modelo.Solicitud;

/**
 * Calcula los indicadores del panel del administrador con consultas COUNT
 * generadas por Spring Data JPA (countByEstado, countByArea, countByActivoTrue).
 */
@Service
public class PanelService implements IPanelService {

	@Autowired
	private ISolicitud solicitudData;

	@Autowired
	private IEstadoSolicitud estadoData;

	@Autowired
	private IArea areaData;

	@Autowired
	private IUsuario usuarioData;

	@Override
	public long totalSolicitudes() {
		return solicitudData.count(); // SELECT COUNT(*) FROM solicitud
	}

	@Override
	public long solicitudesAbiertas() {
		long terminadas = 0;
		for (EstadoSolicitud estado : estadoData.findAllByOrderByOrden()) {
			if (estado.getCodigo().equals(EstadoSolicitud.CERRADA) || estado.getCodigo().equals(EstadoSolicitud.ANULADA)) {
				terminadas += solicitudData.countByEstado(estado);
			}
		}
		return totalSolicitudes() - terminadas;
	}

	@Override
	public long usuariosActivos() {
		return usuarioData.countByActivoTrue();
	}

	@Override
	public Map<EstadoSolicitud, Long> solicitudesPorEstado() {
		Map<EstadoSolicitud, Long> resultado = new LinkedHashMap<>(); // conserva el orden
		for (EstadoSolicitud estado : estadoData.findAllByOrderByOrden()) {
			resultado.put(estado, solicitudData.countByEstado(estado));
		}
		return resultado;
	}

	@Override
	public Map<Area, Long> solicitudesPorArea() {
		Map<Area, Long> resultado = new LinkedHashMap<>();
		for (Area area : areaData.findByActivoTrueOrderByNombre()) {
			resultado.put(area, solicitudData.countByArea(area));
		}
		return resultado;
	}

	@Override
	public List<Solicitud> ultimasSolicitudes() {
		return solicitudData.findTop5ByOrderByFechaRegistroDesc();
	}
}
