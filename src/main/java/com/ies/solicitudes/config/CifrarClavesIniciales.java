package com.ies.solicitudes.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ies.solicitudes.interfaces.IUsuario;
import com.ies.solicitudes.modelo.Usuario;

@Component
public class CifrarClavesIniciales implements CommandLineRunner {

	@Autowired
	private IUsuario usuarioData;

	@Autowired
	private PasswordEncoder encoder;

	@Override
	public void run(String... args) {
		for (Usuario usuario : usuarioData.findAll()) {
			String clave = usuario.getPassword();
			// Los hash de BCrypt empiezan con "$2": esas ya están cifradas
			if (clave != null && !clave.startsWith("$2")) {
				usuario.setPassword(encoder.encode(clave));
				usuarioData.save(usuario);
				System.out.println("Contraseña cifrada para el usuario: " + usuario.getUsername());
			}
		}
	}
}