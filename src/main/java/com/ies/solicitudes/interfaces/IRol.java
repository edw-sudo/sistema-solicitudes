package com.ies.solicitudes.interfaces;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ies.solicitudes.modelo.Rol;

@Repository
public interface IRol extends JpaRepository<Rol, Integer> {

	List<Rol> findAllByOrderByNombre();
}
