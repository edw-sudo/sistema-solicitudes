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

/** Cada fila es un cambio en la solicitud (trazabilidad). */
@Entity
@Table(name = "historial_solicitud")
public class HistorialSolicitud {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_historial")
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "id_solicitud")
	private Solicitud solicitud;

	// Quién hizo el cambio
	@ManyToOne
	@JoinColumn(name = "id_usuario")
	private Usuario usuario;

	private String accion;

	@ManyToOne
	@JoinColumn(name = "id_estado_anterior")
	private EstadoSolicitud estadoAnterior;

	@ManyToOne
	@JoinColumn(name = "id_estado_nuevo")
	private EstadoSolicitud estadoNuevo;

	private String observacion;

	@Column(name = "fecha_cambio")
	private LocalDateTime fechaCambio;

	public HistorialSolicitud() {
	}

	public HistorialSolicitud(Solicitud solicitud, Usuario usuario, String accion,
			EstadoSolicitud estadoAnterior, EstadoSolicitud estadoNuevo, String observacion) {
		this.solicitud = solicitud;
		this.usuario = usuario;
		this.accion = accion;
		this.estadoAnterior = estadoAnterior;
		this.estadoNuevo = estadoNuevo;
		this.observacion = observacion;
		this.fechaCambio = LocalDateTime.now();
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Solicitud getSolicitud() {
		return solicitud;
	}

	public void setSolicitud(Solicitud solicitud) {
		this.solicitud = solicitud;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public String getAccion() {
		return accion;
	}

	public void setAccion(String accion) {
		this.accion = accion;
	}

	public EstadoSolicitud getEstadoAnterior() {
		return estadoAnterior;
	}

	public void setEstadoAnterior(EstadoSolicitud estadoAnterior) {
		this.estadoAnterior = estadoAnterior;
	}

	public EstadoSolicitud getEstadoNuevo() {
		return estadoNuevo;
	}

	public void setEstadoNuevo(EstadoSolicitud estadoNuevo) {
		this.estadoNuevo = estadoNuevo;
	}

	public String getObservacion() {
		return observacion;
	}

	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}

	public LocalDateTime getFechaCambio() {
		return fechaCambio;
	}

	public void setFechaCambio(LocalDateTime fechaCambio) {
		this.fechaCambio = fechaCambio;
	}
}
