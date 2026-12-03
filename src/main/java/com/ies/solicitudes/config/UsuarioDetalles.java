package com.ies.solicitudes.config;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ies.solicitudes.modelo.Usuario;


public class UsuarioDetalles implements UserDetails {

	private static final long serialVersionUID = 1L;

	private final Usuario usuario;

	public UsuarioDetalles(Usuario usuario) {
		this.usuario = usuario;
	}

	
	public Usuario getUsuario() {
		return usuario;
	}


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

	@Override
	public boolean isEnabled() {
		return usuario.isActivo();
	}
}
