package com.ies.solicitudes.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ies.solicitudes.config.UsuarioDetalles;
import com.ies.solicitudes.excepcion.ReglaNegocioException;
import com.ies.solicitudes.interfaceService.IUsuarioService;
import com.ies.solicitudes.interfaces.IArea;
import com.ies.solicitudes.interfaces.IRol;
import com.ies.solicitudes.interfaces.IUsuario;
import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.Rol;
import com.ies.solicitudes.modelo.Usuario;

/**
 * Usuarios del sistema.
 * 1) Para Spring Security: busca al usuario en la tabla "usuario" (loadUserByUsername).
 *    La contraseña la compara Spring Security con el hash BCrypt.
 * 2) Para el administrador: listar, registrar, editar y activar/desactivar usuarios.
 */
@Service
public class UsuarioService implements IUsuarioService {

	private static final int CLAVE_MINIMA = 6;

	@Autowired
	private IUsuario data;

	@Autowired
	private IRol rolData;

	@Autowired
	private IArea areaData;

	@Autowired
	private PasswordEncoder encoder;

	// ================================================================
	// SPRING SECURITY
	// ================================================================

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Usuario usuario = data.findByUsername(username.trim())
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
		return new UsuarioDetalles(usuario);
	}

	// ================================================================
	// GESTIÓN DE USUARIOS (ADMINISTRADOR)
	// ================================================================

	@Override
	public List<Usuario> listar() {
		return data.findAllByOrderByNombre();
	}

	@Override
	public Usuario buscarPorId(int id) {
		return data.findById(id)
				.orElseThrow(() -> new ReglaNegocioException("El usuario no existe."));
	}

	@Override
	@Transactional
	public Usuario guardar(Usuario usuario, String clave, Integer idAdminActual) {
		boolean esNuevo = (usuario.getId() == null);
		Usuario actual = esNuevo ? null : buscarPorId(usuario.getId());

		// Limpieza de espacios
		usuario.setUsername(usuario.getUsername().trim());
		usuario.setNombre(usuario.getNombre().trim());
		usuario.setCorreo(usuario.getCorreo().trim().toLowerCase());

		// Regla 1: el rol es obligatorio y debe existir
		if (usuario.getRol() == null || usuario.getRol().getId() == null) {
			throw new ReglaNegocioException("Seleccione el rol del usuario.");
		}
		Rol rol = rolData.findById(usuario.getRol().getId())
				.orElseThrow(() -> new ReglaNegocioException("El rol seleccionado no existe."));
		usuario.setRol(rol);

		// Regla 2: datos según el rol
		//   ESTUDIANTE -> código de estudiante obligatorio, sin área
		//   PERSONAL   -> área obligatoria, sin código
		//   ADMIN      -> sin área ni código
		String codigo = usuario.getCodigoEstudiante() == null ? "" : usuario.getCodigoEstudiante().trim();
		Integer idArea = (usuario.getArea() == null) ? null : usuario.getArea().getId();
		usuario.setCodigoEstudiante(null);
		usuario.setArea(null);
		if (rol.getNombre().equals("ESTUDIANTE")) {
			if (codigo.isEmpty()) {
				throw new ReglaNegocioException("El código de estudiante es obligatorio para el rol Estudiante.");
			}
			usuario.setCodigoEstudiante(codigo.toUpperCase());
		} else if (rol.getNombre().equals("PERSONAL")) {
			if (idArea == null) {
				throw new ReglaNegocioException("Seleccione el área del personal administrativo.");
			}
			Area area = areaData.findById(idArea)
					.orElseThrow(() -> new ReglaNegocioException("El área seleccionada no existe."));
			usuario.setArea(area);
		}

		// Regla 3: usuario, correo y código de estudiante no se repiten
		data.findByUsername(usuario.getUsername()).ifPresent(otro -> {
			if (!otro.getId().equals(usuario.getId())) {
				throw new ReglaNegocioException("El usuario \"" + usuario.getUsername() + "\" ya existe.");
			}
		});
		data.findByCorreo(usuario.getCorreo()).ifPresent(otro -> {
			if (!otro.getId().equals(usuario.getId())) {
				throw new ReglaNegocioException("El correo " + usuario.getCorreo() + " ya está registrado.");
			}
		});
		if (usuario.getCodigoEstudiante() != null) {
			data.findByCodigoEstudiante(usuario.getCodigoEstudiante()).ifPresent(otro -> {
				if (!otro.getId().equals(usuario.getId())) {
					throw new ReglaNegocioException("El código " + usuario.getCodigoEstudiante() + " ya está registrado.");
				}
			});
		}

		// Regla 4: el administrador no puede desactivarse ni quitarse el rol ADMIN a sí mismo
		if (!esNuevo && usuario.getId().equals(idAdminActual)
				&& (!usuario.isActivo() || !rol.getNombre().equals("ADMIN"))) {
			throw new ReglaNegocioException("No puede desactivar su propia cuenta ni quitarle el rol de administrador.");
		}

		// Regla 5: contraseña cifrada con BCrypt
		//   Nuevo: obligatoria. Edición: si se deja vacía se conserva el hash actual.
		String claveLimpia = (clave == null) ? "" : clave.trim();
		if (esNuevo && claveLimpia.isEmpty()) {
			throw new ReglaNegocioException("La contraseña es obligatoria para un usuario nuevo.");
		}
		if (!claveLimpia.isEmpty()) {
			if (claveLimpia.length() < CLAVE_MINIMA) {
				throw new ReglaNegocioException("La contraseña debe tener al menos " + CLAVE_MINIMA + " caracteres.");
			}
			usuario.setPassword(encoder.encode(claveLimpia));
		} else {
			usuario.setPassword(actual.getPassword());
		}

		return data.save(usuario); // INSERT si es nuevo, UPDATE si ya tiene id
	}

	@Override
	@Transactional
	public Usuario cambiarActivo(int id, Integer idAdminActual) {
		Usuario usuario = buscarPorId(id);
		if (usuario.getId().equals(idAdminActual)) {
			throw new ReglaNegocioException("No puede desactivar su propia cuenta.");
		}
		usuario.setActivo(!usuario.isActivo()); // un usuario inactivo ya no puede iniciar sesión
		return data.save(usuario);
	}

	@Override
	public List<Rol> listarRoles() {
		return rolData.findAllByOrderByNombre();
	}

	@Override
	public List<Area> listarAreas() {
		return areaData.findByActivoTrueOrderByNombre();
	}
}
