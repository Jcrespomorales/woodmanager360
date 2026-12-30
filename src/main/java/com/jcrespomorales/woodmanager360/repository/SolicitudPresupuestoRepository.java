package com.jcrespomorales.woodmanager360.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.jcrespomorales.woodmanager360.entity.SolicitudPresupuesto;
import com.jcrespomorales.woodmanager360.entity.EstadoSolicitud;

/**
 * Repositorio de acceso a datos para la entidad {@link SolicitudPresupuesto}.
 *
 * Proporciona operaciones CRUD heredadas de {@link JpaRepository} y consultas
 * derivadas por nombre de metodo.
 */
public interface SolicitudPresupuestoRepository extends JpaRepository<SolicitudPresupuesto, Long> {
	/**
	 * Busca solicitudes cuyos estados coincidan con los indicados.
	 */
	List<SolicitudPresupuesto> findByEstadoIn(List<EstadoSolicitud> estados);
}