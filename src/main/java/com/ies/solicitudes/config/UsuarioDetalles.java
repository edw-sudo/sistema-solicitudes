package com.ies.solicitudes.config;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ies.solicitudes.modelo.Usuario;

/**
 * Adaptador entre nuestra entidad Usuario y Spring Security.
 * Spring Security trabaja con UserDetails; aquí le decimos de dónde sacar
 * el usuario, la contraseña (hash BCrypt), el rol y si la cuenta está activa.
 * Se guarda en la sesión al iniciar sesión, por eso los controladores
 * lo reciben con @AuthenticationPrincipal.
 */
public class UsuarioDetalles implements UserDetails {

	private static final long serialVersionUID = 1L;

	private final Usuario usuario;

	public UsuarioDetalles(Usuario usuario) {
		this.usuario = usuario;
	}

	/** La entidad completa, para usarla en los servicios. */
	public Usuario getUsuario() {
		return usuario;
	}

	/**
	 * El rol de la tabla "rol" convertido en autoridad de Spring Security.
	 * Spring espera el prefijo ROLE_: ADMIN -> ROLE_ADMIN, y así hasRole("ADMIN") funciona.
	 */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre()));
	}

	@Override
	public String getPassword() {
		return usuario.getPassword();
	}

	@Override
	public String getUsername() {
		return usuario.getUsername();
	}

	/** Una cuenta inactiva no puede iniciar sesión (Spring lanza DisabledException). */
	@Override
	public boolean isEnabled() {
		return usuario.isActivo();
	}
}
