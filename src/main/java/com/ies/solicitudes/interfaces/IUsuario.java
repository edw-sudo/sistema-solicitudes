package com.ies.solicitudes.interfaces;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ies.solicitudes.modelo.Usuario;

@Repository
public interface IUsuario extends JpaRepository<Usuario, Integer> {

	// SELECT * FROM usuario WHERE username = ?
	Optional<Usuario> findByUsername(String username);

	// Para validar que no se repitan
	Optional<Usuario> findByCorreo(String correo);

	Optional<Usuario> findByCodigoEstudiante(String codigoEstudiante);

	// Listado del administrador ordenado por nombre
	List<Usuario> findAllByOrderByNombre();

	// Indicador del panel: SELECT COUNT(*) FROM usuario WHERE activo = true
	long countByActivoTrue();
}
