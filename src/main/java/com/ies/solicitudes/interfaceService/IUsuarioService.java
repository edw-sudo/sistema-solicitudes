package com.ies.solicitudes.interfaceService;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.Rol;
import com.ies.solicitudes.modelo.Usuario;

/**
 * Servicio de usuarios.
 * - Extiende UserDetailsService: Spring Security lo usa para buscar al usuario
 *   en MySQL cuando alguien inicia sesión (método loadUserByUsername).
 * - Además ofrece la gestión de usuarios del administrador.
 */
public interface IUsuarioService extends UserDetailsService {

	public List<Usuario> listar();

	public Usuario buscarPorId(int id);

	/**
	 * Registra o actualiza un usuario.
	 * @param clave contraseña escrita en el formulario (obligatoria al registrar;
	 *              al editar, si se deja vacía se conserva la actual)
	 * @param idAdminActual id del administrador que hace el cambio
	 */
	public Usuario guardar(Usuario usuario, String clave, Integer idAdminActual);

	/** Activa o desactiva la cuenta (no se eliminan usuarios porque tienen historial). */
	public Usuario cambiarActivo(int id, Integer idAdminActual);

	public List<Rol> listarRoles();

	public List<Area> listarAreas();
}
