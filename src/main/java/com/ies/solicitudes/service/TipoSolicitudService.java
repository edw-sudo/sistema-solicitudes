package com.ies.solicitudes.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ies.solicitudes.excepcion.ReglaNegocioException;
import com.ies.solicitudes.interfaceService.ITipoSolicitudService;
import com.ies.solicitudes.interfaces.IArea;
import com.ies.solicitudes.interfaces.ISolicitud;
import com.ies.solicitudes.interfaces.ITipoSolicitud;
import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.TipoSolicitud;

@Service
public class TipoSolicitudService implements ITipoSolicitudService {

	@Autowired
	private ITipoSolicitud data;

	@Autowired
	private IArea areaData;

	@Autowired
	private ISolicitud solicitudData;

	@Override
	public List<TipoSolicitud> listar() {
		return data.findAllByOrderByNombre();
	}

	@Override
	public List<TipoSolicitud> listarActivos() {
		return data.findByActivoTrueOrderByNombre();
	}

	@Override
	public TipoSolicitud buscarPorId(int id) {
		return data.findById(id)
				.orElseThrow(() -> new ReglaNegocioException("El tipo de solicitud no existe."));
	}

	@Override
	@Transactional
	public TipoSolicitud guardar(TipoSolicitud tipo) {
		// Regla 1: debe tener un área responsable
		if (tipo.getArea() == null || tipo.getArea().getId() == null) {
			throw new ReglaNegocioException("Seleccione el área responsable.");
		}
		Area area = areaData.findById(tipo.getArea().getId())
				.orElseThrow(() -> new ReglaNegocioException("El área seleccionada no existe."));
		tipo.setArea(area);

		// Regla 2: el nombre no se puede repetir
		tipo.setNombre(tipo.getNombre().trim());
		TipoSolicitud existente = data.findByNombre(tipo.getNombre()).orElse(null);
		if (existente != null && !existente.getId().equals(tipo.getId())) {
			throw new ReglaNegocioException("Ya existe un tipo de solicitud con el nombre \"" + tipo.getNombre() + "\".");
		}

		return data.save(tipo); // INSERT si id es null, UPDATE si ya tiene id
	}

	@Override
	@Transactional
	public void eliminar(int id) {
		TipoSolicitud tipo = buscarPorId(id);

		// Regla 3: no se elimina un tipo que ya usan algunas solicitudes
		if (solicitudData.existsByTipo(tipo)) {
			throw new ReglaNegocioException("No se puede eliminar \"" + tipo.getNombre()
					+ "\" porque tiene solicitudes registradas. Puede desactivarlo desde Editar.");
		}
		data.delete(tipo);
	}

	@Override
	public List<Area> listarAreas() {
		return areaData.findByActivoTrueOrderByNombre();
	}
}
