package com.ies.solicitudes.interfaceService;

import java.util.List;

import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.TipoSolicitud;

public interface ITipoSolicitudService {

	public List<TipoSolicitud> listar();

	public List<TipoSolicitud> listarActivos();

	public TipoSolicitud buscarPorId(int id);

	public TipoSolicitud guardar(TipoSolicitud tipo);

	public void eliminar(int id);

	public List<Area> listarAreas();
}
