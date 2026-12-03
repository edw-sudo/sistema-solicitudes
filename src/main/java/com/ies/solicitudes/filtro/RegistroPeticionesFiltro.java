package com.ies.solicitudes.filtro;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


public class RegistroPeticionesFiltro extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		long inicio = System.currentTimeMillis();

		filterChain.doFilter(request, response);

		long tiempo = System.currentTimeMillis() - inicio;
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String usuario = (auth != null) ? auth.getName() : "anónimo";
		System.out.println("[Filtro] " + request.getMethod() + " " + request.getRequestURI()
				+ " | usuario: " + usuario + " | estado: " + response.getStatus() + " | " + tiempo + " ms");
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String ruta = request.getRequestURI();
		return ruta.startsWith("/css/") || ruta.startsWith("/js/") || ruta.startsWith("/img/")
				|| ruta.equals("/favicon.ico");
	}
}
