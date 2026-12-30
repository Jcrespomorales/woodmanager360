package com.jcrespomorales.woodmanager360.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.jcrespomorales.woodmanager360.dto.ActualizarPresupuestoDTO;
import com.jcrespomorales.woodmanager360.entity.Presupuesto;
import com.jcrespomorales.woodmanager360.service.PresupuestoService;

/**
 * Controlador REST para la gestión de presupuestos.
 */
@RestController
@RequestMapping("/api/presupuestos")
public class PresupuestoController {

    private final PresupuestoService presupuestoService;

    public PresupuestoController(PresupuestoService presupuestoService) {
        this.presupuestoService = presupuestoService;
    }

    /**
     * Obtiene todos los presupuestos.
     */
    @GetMapping
    public ResponseEntity<List<Presupuesto>> listar() {

        return ResponseEntity.ok(
                presupuestoService.obtenerTodos());
    }

    /**
     * Obtiene un presupuesto por su identificador.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Presupuesto> obtenerPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                presupuestoService.obtenerPorId(id));
    }

    /**
     * Crea un presupuesto asociado a una solicitud.
     */
    @PostMapping
    public ResponseEntity<Presupuesto> crear(
            @Valid @RequestBody Presupuesto presupuesto) {

        return ResponseEntity.ok(
                presupuestoService.crear(presupuesto));
    }
    
    /**
     * Acepta un presupuesto pendiente de respuesta.
     *
     * @param id identificador del presupuesto
     * @return presupuesto actualizado
     */
    @PutMapping("/{id}/aceptar")
    public ResponseEntity<Presupuesto> aceptar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                presupuestoService.aceptar(id));
    }
    
    /**
     * Rechaza un presupuesto pendiente de respuesta.
     *
     * @param id identificador del presupuesto
     * @return presupuesto actualizado
     */
    @PutMapping("/{id}/rechazar")
    public ResponseEntity<Presupuesto> rechazar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                presupuestoService.rechazar(id));
    }
    
    /**
     * Obtiene los presupuestos asociados a un usuario.
     *
     * @param id identificador del usuario
     * @return lista de presupuestos
     */
    @GetMapping("/usuario/{id}")
    public ResponseEntity<List<Presupuesto>> obtenerPorUsuario(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                presupuestoService.obtenerPorUsuario(id));
    }
    
    /**
     * Actualiza un presupuesto pendiente.
     *
     * @param id identificador del presupuesto
     * @param dto datos actualizados
     * @return presupuesto actualizado
     */
    @PutMapping("/{id}")
    public ResponseEntity<Presupuesto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarPresupuestoDTO dto) {

        return ResponseEntity.ok(
                presupuestoService.actualizar(id, dto));
    }
    
}