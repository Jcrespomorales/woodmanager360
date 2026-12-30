package com.jcrespomorales.woodmanager360.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jcrespomorales.woodmanager360.entity.Presupuesto;

/**
 * Repositorio de acceso a datos para la entidad {@link Presupuesto}.
 *
 * Incluye operaciones CRUD heredadas de {@link JpaRepository}
 * y consultas derivadas por convencion de nombres.
 */
public interface PresupuestoRepository
        extends JpaRepository<Presupuesto, Long> {

    /**
     * Busca el presupuesto asociado a una solicitud.
     *
     * @param solicitudId identificador de la solicitud
     * @return presupuesto asociado, si existe
     */
    Optional<Presupuesto> findBySolicitudId(Long solicitudId);

    /**
     * Comprueba si una solicitud ya tiene un presupuesto asociado.
     *
     * @param solicitudId identificador de la solicitud
     * @return true si existe presupuesto para la solicitud
     */
    boolean existsBySolicitudId(Long solicitudId);
    
    /**
     * Busca los presupuestos asociados a un usuario.
     *
     * @param usuarioId identificador del usuario
     * @return lista de presupuestos
     */
    List<Presupuesto> findBySolicitudUsuarioId(Long usuarioId);
}