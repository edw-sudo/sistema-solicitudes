package com.ies.solicitudes.modelo;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Usuario del sistema. Una sola tabla para los tres perfiles:
 * - codigoEstudiante solo se usa para estudiantes.
 * - area solo se usa para el personal administrativo.
 */
@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_usuario")
	private Integer id;

	@NotBlank(message = "El usuario es obligatorio")
	@Size(min = 3, max = 50, message = "El usuario debe tener entre 3 y 50 caracteres")
	private String username;

	private String password; // hash BCrypt; nunca se muestra en los formularios

	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 120, message = "El nombre admite como máximo 120 caracteres")
	private String nombre;

	@NotBlank(message = "El correo es obligatorio")
	@Email(message = "Ingrese un correo válido")
	@Size(max = 120, message = "El correo admite como máximo 120 caracteres")
	private String correo;

	@Size(max = 20, message = "El código admite como máximo 20 caracteres")
	@Column(name = "codigo_estudiante")
	private String codigoEstudiante;

	private boolean activo = true;

	@ManyToOne
	@JoinColumn(name = "id_rol")
	private Rol rol;

	@ManyToOne
	@JoinColumn(name = "id_area")
	private Area area;

	public Usuario() {
	}

	/** Atajo para preguntar el rol: usuario.tieneRol("ADMIN") */
	public boolean tieneRol(String nombreRol) {
		return rol != null && rol.getNombre().equals(nombreRol);
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getCodigoEstudiante() {
		return codigoEstudiante;
	}

	public void setCodigoEstudiante(String codigoEstudiante) {
		this.codigoEstudiante = codigoEstudiante;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}

	public Rol getRol() {
		return rol;
	}

	public void setRol(Rol rol) {
		this.rol = rol;
	}

	public Area getArea() {
		return area;
	}

	public void setArea(Area area) {
		this.area = area;
	}
}
