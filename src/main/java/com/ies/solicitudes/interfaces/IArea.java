package com.ies.solicitudes.interfaces;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ies.solicitudes.modelo.Area;

@Repository
public interface IArea extends JpaRepository<Area, Integer> {

	// SELECT * FROM area WHERE activo = true ORDER BY nombre
	List<Area> findByActivoTrueOrderByNombre();
}
