package com.jcrespomorales.woodmanager360.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.jcrespomorales.woodmanager360.entity.EstadoSolicitud;
import com.jcrespomorales.woodmanager360.entity.SolicitudPresupuesto;
import com.jcrespomorales.woodmanager360.exception.RecursoNoEncontradoException;
import com.jcrespomorales.woodmanager360.repository.SolicitudPresupuestoRepository;



@Service
/**
 * Servicio de negocio para la gestion de solicitudes de presupuesto.
 *
 * Encapsula las operaciones de consulta, alta y filtrado
 * de solicitudes en funcion de su estado.
 */
public class SolicitudPresupuestoService {

	private final SolicitudPresupuestoRepository repository;

	/**
	 * Construye el servicio con el repositorio de solicitudes.
	 *
	 * @param repository repositorio de solicitudes de presupuesto
	 */
	public SolicitudPresupuestoService(SolicitudPresupuestoRepository repository) {
		this.repository = repository;
	}

	/**
	 * Obtiene todas las solicitudes registradas.
	 *
	 * @return lista completa de solicitudes
	 */
	public List<SolicitudPresupuesto> obtenerTodas() {
		return repository.findAll();
	}

	/**
	 * Busca una solicitud por su identificador.
	 *
	 * @param id identificador de la solicitud
	 * @return solicitud encontrada
	 * @throws RecursoNoEncontradoException si no existe la solicitud
	 */
	public SolicitudPresupuesto obtenerPorId(Long id) {
		return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada"));
	}

	/**
	 * Guarda una nueva solicitud y establece su estado inicial.
	 *
	 * @param solicitud datos de la solicitud a registrar
	 * @return solicitud guardada
	 */
	public SolicitudPresupuesto guardar(SolicitudPresupuesto solicitud) {
		solicitud.setFechaSolicitud(LocalDateTime.now());
		solicitud.setEstado(EstadoSolicitud.PENDIENTE);
		return repository.save(solicitud);
	}
	
	/**
	 * Obtiene las solicitudes pendientes de presupuestar.
	 *
	 * @return solicitudes pendientes o en revisión
	 */
	public List<SolicitudPresupuesto> obtenerPendientes() {

	    return repository.findByEstadoIn(
	            List.of(
	                    EstadoSolicitud.PENDIENTE,
	                    EstadoSolicitud.EN_REVISION
	            )
	    );
	}
	
	/**
	 * Cambia una solicitud pendiente al estado EN_REVISION.
	 *
	 * @param id identificador de la solicitud
	 * @return solicitud actualizada
	 */
	public SolicitudPresupuesto iniciarRevision(Long id) {

	    // Buscar solicitud existente
	    SolicitudPresupuesto solicitud = obtenerPorId(id);

	    // Comprobar que está pendiente
	    if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
	        throw new IllegalStateException(
	                "Solo pueden revisarse solicitudes pendientes");
	    }

	    // Actualizar estado
	    solicitud.setEstado(EstadoSolicitud.EN_REVISION);

	    return repository.save(solicitud);
	}
}