package com.ies.solicitudes.modelo;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "solicitud")
public class Solicitud {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_solicitud")
	private Integer id;

	@Column(name = "codigo_seguimiento")
	private String codigoSeguimiento;

	@NotBlank(message = "El asunto es obligatorio")
	@Size(min = 5, max = 150, message = "El asunto debe tener entre 5 y 150 caracteres")
	private String asunto;

	@NotBlank(message = "La descripción es obligatoria")
	@Size(min = 10, max = 1000, message = "La descripción debe tener entre 10 y 1000 caracteres")
	private String descripcion;

	@Column(name = "fecha_registro")
	private LocalDateTime fechaRegistro;

	@Column(name = "fecha_cierre")
	private LocalDateTime fechaCierre;

	@ManyToOne
	@JoinColumn(name = "id_estudiante")
	private Usuario estudiante;

	@ManyToOne
	@JoinColumn(name = "id_tipo")
	private TipoSolicitud tipo;

	@ManyToOne
	@JoinColumn(name = "id_estado")
	private EstadoSolicitud estado;

	// Área que tiene la solicitud en este momento
	@ManyToOne
	@JoinColumn(name = "id_area")
	private Area area;

	// Personal que la atiende (puede estar vacío)
	@ManyToOne
	@JoinColumn(name = "id_responsable")
	private Usuario responsable;

	public Solicitud() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCodigoSeguimiento() {
		return codigoSeguimiento;
	}

	public void setCodigoSeguimiento(String codigoSeguimiento) {
		this.codigoSeguimiento = codigoSeguimiento;
	}

	public String getAsunto() {
		return asunto;
	}

	public void setAsunto(String asunto) {
		this.asunto = asunto;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public LocalDateTime getFechaRegistro() {
		return fechaRegistro;
	}

	public void setFechaRegistro(LocalDateTime fechaRegistro) {
		this.fechaRegistro = fechaRegistro;
	}

	public LocalDateTime getFechaCierre() {
		return fechaCierre;
	}

	public void setFechaCierre(LocalDateTime fechaCierre) {
		this.fechaCierre = fechaCierre;
	}

	public Usuario getEstudiante() {
		return estudiante;
	}

	public void setEstudiante(Usuario estudiante) {
		this.estudiante = estudiante;
	}

	public TipoSolicitud getTipo() {
		return tipo;
	}

	public void setTipo(TipoSolicitud tipo) {
		this.tipo = tipo;
	}

	public EstadoSolicitud getEstado() {
		return estado;
	}

	public void setEstado(EstadoSolicitud estado) {
		this.estado = estado;
	}

	public Area getArea() {
		return area;
	}

	public void setArea(Area area) {
		this.area = area;
	}

	public Usuario getResponsable() {
		return responsable;
	}

	public void setResponsable(Usuario responsable) {
		this.responsable = responsable;
	}
}
