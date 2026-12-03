package com.ies.solicitudes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ies.solicitudes.filtro.RegistroPeticionesFiltro;

/**
 * Configuración de Spring Security (S13 y Guía 02).
 * - Autenticación: usuarios de la tabla "usuario" (UsuarioService) con contraseñas BCrypt.
 * - Autorización: cada grupo de rutas solo para su rol.
 * - Login con nuestra propia página, logout por POST y protección CSRF activada.
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

	/** BCrypt: Spring Security lo usa para comparar la clave escrita con el hash guardado. */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http
			// 1) AUTORIZACIÓN: qué rutas puede ver cada rol
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/css/**", "/js/**", "/img/**", "/error").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.requestMatchers("/personal/**").hasRole("PERSONAL")
				.requestMatchers("/estudiante/**").hasRole("ESTUDIANTE")
				.anyRequest().authenticated()
			)
			// 2) AUTENTICACIÓN: formulario de login propio (login.html)
			.formLogin(form -> form
				.loginPage("/login")              // GET: muestra nuestra página
				.loginProcessingUrl("/login")     // POST: lo procesa Spring Security
				.defaultSuccessUrl("/", true)     // "/" redirige al inicio de cada rol
				.failureHandler((request, response, exception) -> {
					// Cuenta inactiva -> mensaje propio; credenciales incorrectas -> ?error
					String motivo = (exception instanceof DisabledException) ? "inactivo" : "error";
					response.sendRedirect(request.getContextPath() + "/login?" + motivo);
				})
				.permitAll()
			)
			// 3) CIERRE DE SESIÓN: POST /logout (con token CSRF), invalida la sesión
			.logout(logout -> logout
				.logoutUrl("/logout")
				.logoutSuccessUrl("/login?salir")
				.invalidateHttpSession(true)
				.deleteCookies("JSESSIONID")
				.permitAll()
			)
			// 4) ACCESO DENEGADO: usuario con sesión pero sin el rol de esa ruta
			.exceptionHandling(ex -> ex
				.accessDeniedPage("/acceso-denegado")
			);
		// CSRF queda activado por defecto: Thymeleaf agrega el token en cada th:action

		// 5) Filtro personalizado antes del filtro que procesa usuario/contraseña
		http.addFilterBefore(new RegistroPeticionesFiltro(), UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}
