package com.ies.solicitudes.interfaces;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ies.solicitudes.modelo.HistorialSolicitud;
import com.ies.solicitudes.modelo.Solicitud;

@Repository
public interface IHistorialSolicitud extends JpaRepository<HistorialSolicitud, Integer> {

	// Línea de tiempo de una solicitud, en orden cronológico
	List<HistorialSolicitud> findBySolicitudOrderByFechaCambioAsc(Solicitud solicitud);
}
