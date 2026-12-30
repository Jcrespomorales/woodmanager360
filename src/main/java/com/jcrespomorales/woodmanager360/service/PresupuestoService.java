package com.jcrespomorales.woodmanager360.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jcrespomorales.woodmanager360.entity.Presupuesto;
import com.jcrespomorales.woodmanager360.entity.SolicitudPresupuesto;
import com.jcrespomorales.woodmanager360.exception.RecursoNoEncontradoException;
import com.jcrespomorales.woodmanager360.repository.PresupuestoRepository;
import com.jcrespomorales.woodmanager360.repository.SolicitudPresupuestoRepository;
import com.jcrespomorales.woodmanager360.repository.UsuarioRepository;
import com.jcrespomorales.woodmanager360.entity.EstadoSolicitud;
import com.jcrespomorales.woodmanager360.dto.ActualizarPresupuestoDTO;
import com.jcrespomorales.woodmanager360.entity.EstadoPresupuesto;

@Service
public class PresupuestoService {

	private final PresupuestoRepository presupuestoRepository;
	private final SolicitudPresupuestoRepository solicitudRepository;
	private final UsuarioRepository usuarioRepository;

	public PresupuestoService(PresupuestoRepository presupuestoRepository,
			SolicitudPresupuestoRepository solicitudRepository, UsuarioRepository usuarioRepository) {

		this.presupuestoRepository = presupuestoRepository;
		this.solicitudRepository = solicitudRepository;
		this.usuarioRepository = usuarioRepository;
	}

	/**
	 * Obtiene todos los presupuestos registrados.
	 */
	public List<Presupuesto> obtenerTodos() {
		return presupuestoRepository.findAll();
	}

	/**
	 * Busca un presupuesto por su identificador.
	 */
	public Presupuesto obtenerPorId(Long id) {
		return presupuestoRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Presupuesto no encontrado"));
	}

	/**
	 * Crea un presupuesto a partir de una solicitud existente. Valida los datos,
	 * evita duplicados y actualiza el estado de la solicitud.
	 *
	 * @param presupuesto presupuesto que se desea crear
	 * @return presupuesto guardado
	 */
	@Transactional
	public Presupuesto crear(Presupuesto presupuesto) {

		// 1. Validar que se ha indicado una solicitud
		if (presupuesto == null || presupuesto.getSolicitud() == null || presupuesto.getSolicitud().getId() == null) {

			throw new IllegalArgumentException("Debe indicar una solicitud válida");
		}

		// 2. Validar el precio
		if (presupuesto.getPrecio() == null || presupuesto.getPrecio().signum() <= 0) {

			throw new IllegalArgumentException("El precio debe ser mayor que cero");
		}

		// 3. Validar la fecha de validez
		if (presupuesto.getFechaValidez() != null && presupuesto.getFechaValidez().isBefore(LocalDate.now())) {

			throw new IllegalArgumentException("La fecha de validez no puede ser anterior a hoy");
		}

		Long solicitudId = presupuesto.getSolicitud().getId();

		// 4. Comprobar que la solicitud existe
		SolicitudPresupuesto solicitud = solicitudRepository.findById(solicitudId)
				.orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada"));

		// 5. Impedir presupuestos duplicados
		if (presupuestoRepository.existsBySolicitudId(solicitudId)) {

			throw new IllegalStateException("La solicitud ya tiene un presupuesto");
		}

		// 6. Validar el estado de la solicitud
		if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE &&
		        solicitud.getEstado() != EstadoSolicitud.EN_REVISION) {

			throw new IllegalStateException("La solicitud no admite nuevos presupuestos");
		}

		// 7. Asociar la solicitud
		presupuesto.setSolicitud(solicitud);

		// 8. Establecer valores iniciales
		presupuesto.setFechaCreacion(LocalDateTime.now());
		presupuesto.setEstado(EstadoPresupuesto.PENDIENTE_RESPUESTA);
		
		// 9. Actualizar el estado de la solicitud
		solicitud.setEstado(EstadoSolicitud.PRESUPUESTADA);

		solicitudRepository.save(solicitud);

		// 10. Guardar el presupuesto
		return presupuestoRepository.save(presupuesto);
	}

	/**
	 * Acepta un presupuesto si está pendiente y vigente.
	 *
	 * @param id identificador del presupuesto
	 * @return presupuesto actualizado
	 */
	@Transactional
	public Presupuesto aceptar(Long id) {

		Presupuesto presupuesto = obtenerPorId(id);

		// Comprobar que está pendiente de respuesta
		if (presupuesto.getEstado() != EstadoPresupuesto.PENDIENTE_RESPUESTA) {
			throw new IllegalStateException("El presupuesto no está pendiente de respuesta");
		}

		// Comprobar si ha caducado
		if (presupuesto.getFechaValidez() != null && presupuesto.getFechaValidez().isBefore(LocalDate.now())) {

			presupuesto.setEstado(EstadoPresupuesto.CADUCADO);
			presupuesto.getSolicitud().setEstado(EstadoSolicitud.PRESUPUESTADA);

			return presupuestoRepository.save(presupuesto);
		}

		// Aceptar presupuesto vigente
		presupuesto.setEstado(EstadoPresupuesto.ACEPTADO);
		presupuesto.getSolicitud().setEstado(EstadoSolicitud.ACEPTADA);

		return presupuestoRepository.save(presupuesto);
	}

	/**
	 * Rechaza un presupuesto pendiente de respuesta.
	 *
	 * @param id identificador del presupuesto
	 * @return presupuesto actualizado
	 */
	@Transactional
	public Presupuesto rechazar(Long id) {

		Presupuesto presupuesto = obtenerPorId(id);

		// Solo se pueden rechazar presupuestos pendientes
		if (presupuesto.getEstado() != EstadoPresupuesto.PENDIENTE_RESPUESTA) {
			throw new IllegalStateException("El presupuesto no está pendiente de respuesta");
		}

		presupuesto.setEstado(EstadoPresupuesto.RECHAZADO);

		// Actualizar también el estado de la solicitud
		presupuesto.getSolicitud().setEstado(EstadoSolicitud.RECHAZADA);

		return presupuestoRepository.save(presupuesto);
	}

	/**
	 * Obtiene el presupuesto asociado a una solicitud.
	 *
	 * @param solicitudId identificador de la solicitud
	 * @return presupuesto encontrado
	 */
	public Presupuesto obtenerPorSolicitud(Long solicitudId) {

		// Comprobar que la solicitud existe
		if (!solicitudRepository.existsById(solicitudId)) {
			throw new RecursoNoEncontradoException("Solicitud no encontrada");
		}

		// Buscar el presupuesto asociado
		return presupuestoRepository.findBySolicitudId(solicitudId)
				.orElseThrow(() -> new RecursoNoEncontradoException("La solicitud todavía no tiene presupuesto"));
	}

	/**
	 * Obtiene todos los presupuestos asociados a un cliente.
	 *
	 * @param usuarioId identificador del cliente
	 * @return lista de presupuestos
	 */
	public List<Presupuesto> obtenerPorUsuario(Long usuarioId) {

		// Comprobar que el usuario existe
		if (!usuarioRepository.existsById(usuarioId)) {
			throw new RecursoNoEncontradoException("Usuario no encontrado");
		}

		return presupuestoRepository.findBySolicitudUsuarioId(usuarioId);
	}
	
	/**
	 * Actualiza un presupuesto pendiente de respuesta.
	 *
	 * @param id identificador del presupuesto
	 * @param dto nuevos datos
	 * @return presupuesto actualizado
	 */
	@Transactional
	public Presupuesto actualizar(Long id, ActualizarPresupuestoDTO dto) {

	    Presupuesto presupuesto = obtenerPorId(id);

	    // Solo modificar presupuestos pendientes
	    if (presupuesto.getEstado() != EstadoPresupuesto.PENDIENTE_RESPUESTA) {
	        throw new IllegalStateException(
	                "Solo pueden modificarse presupuestos pendientes");
	    }

	    // Validar fecha de validez
	    if (dto.getFechaValidez() != null &&
	            dto.getFechaValidez().isBefore(LocalDate.now())) {

	        throw new IllegalArgumentException(
	                "La fecha de validez no puede ser anterior a hoy");
	    }

	    // Actualizar campos permitidos
	    presupuesto.setPrecio(dto.getPrecio());
	    presupuesto.setObservaciones(dto.getObservaciones());
	    presupuesto.setFechaValidez(dto.getFechaValidez());

	    return presupuestoRepository.save(presupuesto);
	}
	

}