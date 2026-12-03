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

	// Mis solicitudes (estudiante), de la más reciente a la más antigua
	List<Solicitud> findByEstudianteOrderByFechaRegistroDesc(Usuario estudiante);

	// Bandeja del personal: solicitudes de su área
	List<Solicitud> findByAreaOrderByFechaRegistroDesc(Area area);

	// Bandeja filtrada por estado
	List<Solicitud> findByAreaAndEstadoOrderByFechaRegistroDesc(Area area, EstadoSolicitud estado);

	// ¿Hay solicitudes que usan este tipo? (para no eliminarlo)
	boolean existsByTipo(TipoSolicitud tipo);

	// Indicadores del panel del administrador: SELECT COUNT(*) ... WHERE ...
	long countByEstado(EstadoSolicitud estado);

	long countByArea(Area area);

	// Las 5 solicitudes más recientes de todas las áreas
	List<Solicitud> findTop5ByOrderByFechaRegistroDesc();
}
