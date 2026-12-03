package com.ies.solicitudes.interfaces;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ies.solicitudes.modelo.Usuario;

@Repository
public interface IUsuario extends JpaRepository<Usuario, Integer> {

	Optional<Usuario> findByUsername(String username);

	Optional<Usuario> findByCorreo(String correo);

	Optional<Usuario> findByCodigoEstudiante(String codigoEstudiante);

	List<Usuario> findAllByOrderByNombre();

	long countByActivoTrue();
}
