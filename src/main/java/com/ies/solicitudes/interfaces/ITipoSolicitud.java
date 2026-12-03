package com.ies.solicitudes.interfaces;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ies.solicitudes.modelo.TipoSolicitud;

@Repository
public interface ITipoSolicitud extends JpaRepository<TipoSolicitud, Integer> {

	Optional<TipoSolicitud> findByNombre(String nombre);

	List<TipoSolicitud> findByActivoTrueOrderByNombre();

	List<TipoSolicitud> findAllByOrderByNombre();
}
