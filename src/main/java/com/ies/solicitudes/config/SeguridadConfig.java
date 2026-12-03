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


@Configuration
@EnableWebSecurity
public class SeguridadConfig {


	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http
			
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/css/**", "/js/**", "/img/**", "/error").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.requestMatchers("/personal/**").hasRole("PERSONAL")
				.requestMatchers("/estudiante/**").hasRole("ESTUDIANTE")
				.anyRequest().authenticated()
			)
			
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
			
			.logout(logout -> logout
				.logoutUrl("/logout")
				.logoutSuccessUrl("/login?salir")
				.invalidateHttpSession(true)
				.deleteCookies("JSESSIONID")
				.permitAll()
			)
	
			.exceptionHandling(ex -> ex
				.accessDeniedPage("/acceso-denegado")
			);
		
		http.addFilterBefore(new RegistroPeticionesFiltro(), UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}
