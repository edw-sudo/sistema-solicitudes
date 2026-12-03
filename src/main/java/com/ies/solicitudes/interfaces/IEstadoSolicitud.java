package com.ies.solicitudes.interfaces;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ies.solicitudes.modelo.EstadoSolicitud;

@Repository
public interface IEstadoSolicitud extends JpaRepository<EstadoSolicitud, Integer> {

	Optional<EstadoSolicitud> findByCodigo(String codigo);

	List<EstadoSolicitud> findAllByOrderByOrden();
}
