package com.ies.solicitudes.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ies.solicitudes.excepcion.ReglaNegocioException;
import com.ies.solicitudes.interfaceService.ISolicitudService;
import com.ies.solicitudes.interfaces.IArea;
import com.ies.solicitudes.interfaces.IEstadoSolicitud;
import com.ies.solicitudes.interfaces.IHistorialSolicitud;
import com.ies.solicitudes.interfaces.ISolicitud;
import com.ies.solicitudes.interfaces.ITipoSolicitud;
import com.ies.solicitudes.modelo.Area;
import com.ies.solicitudes.modelo.EstadoSolicitud;
import com.ies.solicitudes.modelo.HistorialSolicitud;
import com.ies.solicitudes.modelo.Solicitud;
import com.ies.solicitudes.modelo.TipoSolicitud;
import com.ies.solicitudes.modelo.Usuario;

@Service
public class SolicitudService implements ISolicitudService {

	/**
	 * Regla de negocio principal: a qué estados puede pasar una solicitud
	 * desde su estado actual. Cerrada y Anulada no tienen salida.
	 */
	private static final Map<String, List<String>> TRANSICIONES = Map.of(
			EstadoSolicitud.REGISTRADA, List.of(EstadoSolicitud.EN_ATENCION, EstadoSolicitud.DERIVADA, EstadoSolicitud.ANULADA),
			EstadoSolicitud.DERIVADA, List.of(EstadoSolicitud.EN_ATENCION, EstadoSolicitud.DERIVADA, EstadoSolicitud.ANULADA),
			EstadoSolicitud.EN_ATENCION, List.of(EstadoSolicitud.OBSERVADA, EstadoSolicitud.RESUELTA, EstadoSolicitud.DERIVADA, EstadoSolicitud.ANULADA),
			EstadoSolicitud.OBSERVADA, List.of(EstadoSolicitud.EN_ATENCION, EstadoSolicitud.ANULADA),
			EstadoSolicitud.RESUELTA, List.of(EstadoSolicitud.CERRADA),
			EstadoSolicitud.CERRADA, List.of(),
			EstadoSolicitud.ANULADA, List.of());

	// Estados que exigen escribir una observación o respuesta
	private static final List<String> REQUIEREN_OBSERVACION = List.of(
			EstadoSolicitud.OBSERVADA, EstadoSolicitud.RESUELTA, EstadoSolicitud.CERRADA, EstadoSolicitud.ANULADA);

	@Autowired
	private ISolicitud data;

	@Autowired
	private IEstadoSolicitud estadoData;

	@Autowired
	private ITipoSolicitud tipoData;

	@Autowired
	private IArea areaData;

	@Autowired
	private IHistorialSolicitud historialData;

	// =====================================================================
	// ESTUDIANTE
	// =====================================================================

	@Override
	@Transactional
	public Solicitud registrar(Solicitud solicitud, Usuario estudiante) {
		// 1. Validar el tipo elegido
		if (solicitud.getTipo() == null || solicitud.getTipo().getId() == null) {
			throw new ReglaNegocioException("Seleccione el tipo de solicitud.");
		}
		TipoSolicitud tipo = tipoData.findById(solicitud.getTipo().getId())
				.orElseThrow(() -> new ReglaNegocioException("El tipo de solicitud no existe."));
		if (!tipo.isActivo()) {
			throw new ReglaNegocioException("El tipo de solicitud seleccionado no está disponible.");
		}

		// 2. Completar los datos que no vienen del formulario
		EstadoSolicitud registrada = estado(EstadoSolicitud.REGISTRADA);
		solicitud.setId(null);
		solicitud.setTipo(tipo);
		solicitud.setEstudiante(estudiante);
		solicitud.setEstado(registrada);
		solicitud.setArea(tipo.getArea()); // va al área responsable del tipo
		solicitud.setResponsable(null);
		solicitud.setFechaRegistro(LocalDateTime.now());
		solicitud.setFechaCierre(null);
		solicitud.setAsunto(solicitud.getAsunto().trim());
		solicitud.setDescripcion(solicitud.getDescripcion().trim());

		// 3. Guardar y generar el código único con el id: SOL-2026-0001
		// Código temporal (máx. 20 caracteres) hasta conocer el id
		solicitud.setCodigoSeguimiento("TMP-" + UUID.randomUUID().toString().substring(0, 12));
		data.save(solicitud);
		solicitud.setCodigoSeguimiento(String.format("SOL-%d-%04d",
				solicitud.getFechaRegistro().getYear(), solicitud.getId()));
		data.save(solicitud);

		// 4. Primer evento del historial
		historialData.save(new HistorialSolicitud(solicitud, estudiante, "REGISTRAR",
				null, registrada, "Solicitud registrada por el estudiante."));

		return solicitud;
	}

	@Override
	public List<Solicitud> listarDelEstudiante(Usuario estudiante) {
		return data.findByEstudianteOrderByFechaRegistroDesc(estudiante);
	}

	@Override
	public Solicitud buscarDelEstudiante(int id, Usuario estudiante) {
		Solicitud solicitud = data.findById(id).orElse(null);
		// El estudiante solo puede ver SUS solicitudes
		if (solicitud == null || !solicitud.getEstudiante().getId().equals(estudiante.getId())) {
			throw new ReglaNegocioException("La solicitud no existe o no le pertenece.");
		}
		return solicitud;
	}

	// =====================================================================
	// PERSONAL ADMINISTRATIVO
	// =====================================================================

	@Override
	public List<Solicitud> listarBandeja(Usuario personal, String codigoEstado) {
		Area area = personal.getArea();
		if (codigoEstado == null || codigoEstado.isBlank()) {
			return data.findByAreaOrderByFechaRegistroDesc(area);
		}
		return data.findByAreaAndEstadoOrderByFechaRegistroDesc(area, estado(codigoEstado));
	}

	@Override
	public Solicitud buscarParaPersonal(int id, Usuario personal) {
		Solicitud solicitud = data.findById(id).orElse(null);
		// El personal solo atiende solicitudes de su área
		if (solicitud == null || !solicitud.getArea().getId().equals(personal.getArea().getId())) {
			throw new ReglaNegocioException("La solicitud no existe o no pertenece a su área.");
		}
		return solicitud;
	}

	@Override
	public List<EstadoSolicitud> estadosPermitidos(Solicitud solicitud) {
		List<EstadoSolicitud> permitidos = new ArrayList<>();
		for (String codigo : TRANSICIONES.get(solicitud.getEstado().getCodigo())) {
			permitidos.add(estado(codigo));
		}
		return permitidos;
	}

	@Override
	@Transactional
	public void cambiarEstado(int idSolicitud, String codigoNuevoEstado, Integer idAreaDestino,
			String observacion, Usuario personal) {

		Solicitud solicitud = buscarParaPersonal(idSolicitud, personal);
		EstadoSolicitud anterior = solicitud.getEstado();
		String obs = (observacion == null) ? "" : observacion.trim();

		// Regla 1: la transición debe estar permitida
		if (codigoNuevoEstado == null || !TRANSICIONES.get(anterior.getCodigo()).contains(codigoNuevoEstado)) {
			throw new ReglaNegocioException("No se puede pasar de \"" + anterior.getNombre()
					+ "\" al estado seleccionado.");
		}

		// Regla 2: algunos estados exigen observación
		if (REQUIEREN_OBSERVACION.contains(codigoNuevoEstado) && obs.length() < 5) {
			throw new ReglaNegocioException("Escriba una observación o respuesta (mínimo 5 caracteres).");
		}

		EstadoSolicitud nuevo = estado(codigoNuevoEstado);
		String accion = "CAMBIAR_ESTADO";

		switch (codigoNuevoEstado) {
			case EstadoSolicitud.DERIVADA -> {
				// Regla 3: derivar exige un área distinta a la actual
				if (idAreaDestino == null) {
					throw new ReglaNegocioException("Seleccione el área a la que se deriva la solicitud.");
				}
				if (idAreaDestino.equals(solicitud.getArea().getId())) {
					throw new ReglaNegocioException("La solicitud ya se encuentra en esa área.");
				}
				Area destino = areaData.findById(idAreaDestino)
						.orElseThrow(() -> new ReglaNegocioException("El área seleccionada no existe."));
				solicitud.setArea(destino);
				solicitud.setResponsable(null); // queda pendiente de asignación en la nueva área
				accion = "DERIVAR";
				if (obs.isEmpty()) {
					obs = "Derivada a " + destino.getNombre() + ".";
				}
			}
			case EstadoSolicitud.EN_ATENCION -> {
				solicitud.setResponsable(personal); // quien la toma queda como responsable
				accion = "ATENDER";
			}
			case EstadoSolicitud.CERRADA -> {
				solicitud.setFechaCierre(LocalDateTime.now());
				accion = "CERRAR";
			}
			case EstadoSolicitud.ANULADA -> accion = "ANULAR";
			default -> {
				// OBSERVADA o RESUELTA: solo cambia el estado
			}
		}

		solicitud.setEstado(nuevo);
		data.save(solicitud);

		// Trazabilidad: se guarda quién, cuándo, estado anterior, nuevo y observación
		historialData.save(new HistorialSolicitud(solicitud, personal, accion,
				anterior, nuevo, obs.isEmpty() ? null : obs));
	}

	// =====================================================================
	// COMÚN
	// =====================================================================

	@Override
	public List<HistorialSolicitud> historial(Solicitud solicitud) {
		return historialData.findBySolicitudOrderByFechaCambioAsc(solicitud);
	}

	@Override
	public List<EstadoSolicitud> listarEstados() {
		return estadoData.findAllByOrderByOrden();
	}

	private EstadoSolicitud estado(String codigo) {
		return estadoData.findByCodigo(codigo)
				.orElseThrow(() -> new ReglaNegocioException("Estado no configurado: " + codigo));
	}
}
