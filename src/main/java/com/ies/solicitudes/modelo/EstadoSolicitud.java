package com.ies.solicitudes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "estado_solicitud")
public class EstadoSolicitud {

	// Códigos de los estados (iguales a los del script SQL)
	public static final String REGISTRADA = "REGISTRADA";
	public static final String DERIVADA = "DERIVADA";
	public static final String EN_ATENCION = "EN_ATENCION";
	public static final String OBSERVADA = "OBSERVADA";
	public static final String RESUELTA = "RESUELTA";
	public static final String CERRADA = "CERRADA";
	public static final String ANULADA = "ANULADA";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_estado")
	private Integer id;

	private String codigo;

	private String nombre;

	private int orden;

	public EstadoSolicitud() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public int getOrden() {
		return orden;
	}

	public void setOrden(int orden) {
		this.orden = orden;
	}
}
