package com.ies.solicitudes.interfaces;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.EstadoSolicitud;
import com.ies.solicitudes.modelo.Solicitud;
import com.ies.solicitudes.modelo.TipoSolicitud;
import com.ies.solicitudes.modelo.Usuario;

@Repository
public interface ISolicitud extends JpaRepository<Solicitud, Integer> {

	List<Solicitud> findByEstudianteOrderByFechaRegistroDesc(Usuario estudiante);

	List<Solicitud> findByAreaOrderByFechaRegistroDesc(Area area);

	List<Solicitud> findByAreaAndEstadoOrderByFechaRegistroDesc(Area area, EstadoSolicitud estado);

	boolean existsByTipo(TipoSolicitud tipo);

	long countByEstado(EstadoSolicitud estado);

	long countByArea(Area area);

	List<Solicitud> findTop5ByOrderByFechaRegistroDesc();
}
