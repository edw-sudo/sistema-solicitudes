package com.ies.solicitudes.filtro;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro personalizado (Guía 02): se ejecuta una vez por cada petición
 * dentro de la cadena de filtros de Spring Security.
 * Muestra en la consola el método, la ruta, el usuario, el código de respuesta
 * y el tiempo que tardó. Sirve para ver cómo Spring Security protege cada ruta.
 */
public class RegistroPeticionesFiltro extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		long inicio = System.currentTimeMillis();

		// Continúa con el siguiente filtro (y luego el controlador)
		filterChain.doFilter(request, response);

		long tiempo = System.currentTimeMillis() - inicio;
		// Usuario autenticado por Spring Security (o "anonymousUser" si aún no inicia sesión)
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String usuario = (auth != null) ? auth.getName() : "anónimo";
		System.out.println("[Filtro] " + request.getMethod() + " " + request.getRequestURI()
				+ " | usuario: " + usuario + " | estado: " + response.getStatus() + " | " + tiempo + " ms");
	}

	/** No registramos los archivos estáticos (CSS, imágenes) para no llenar la consola. */
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String ruta = request.getRequestURI();
		return ruta.startsWith("/css/") || ruta.startsWith("/js/") || ruta.startsWith("/img/")
				|| ruta.equals("/favicon.ico");
	}
}
