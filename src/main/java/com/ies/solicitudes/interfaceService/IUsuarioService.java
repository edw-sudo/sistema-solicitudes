package com.ies.solicitudes.interfaceService;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.Rol;
import com.ies.solicitudes.modelo.Usuario;


public interface IUsuarioService extends UserDetailsService {

	public List<Usuario> listar();

	public Usuario buscarPorId(int id);


	public Usuario guardar(Usuario usuario, String clave, Integer idAdminActual);

	/** Activa o desactiva la cuenta (no se eliminan usuarios porque tienen historial). */
	public Usuario cambiarActivo(int id, Integer idAdminActual);

	public List<Rol> listarRoles();

	public List<Area> listarAreas();
}
