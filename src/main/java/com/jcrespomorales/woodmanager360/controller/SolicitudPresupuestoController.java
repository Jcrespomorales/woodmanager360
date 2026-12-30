package com.jcrespomorales.woodmanager360.controller;

import java.util.List;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.jcrespomorales.woodmanager360.entity.SolicitudPresupuesto;
import com.jcrespomorales.woodmanager360.service.SolicitudPresupuestoService;
import jakarta.validation.Valid;
import com.jcrespomorales.woodmanager360.entity.Presupuesto;
import com.jcrespomorales.woodmanager360.service.PresupuestoService;

@RestController
@RequestMapping("/api/solicitudes")
/**
 * Controlador REST para la gestion de solicitudes de presupuesto.
 *
 * Expone endpoints para listar, consultar y crear solicitudes,
 * asi como para recuperar el presupuesto asociado a una solicitud.
 */
public class SolicitudPresupuestoController {

	private final SolicitudPresupuestoService service;
	private final PresupuestoService presupuestoService;

	/**
	 * Construye el controlador con los servicios necesarios.
	 *
	 * @param service servicio de solicitudes de presupuesto
	 * @param presupuestoService servicio de presupuestos
	 */
	public SolicitudPresupuestoController(
	        SolicitudPresupuestoService service,
	        PresupuestoService presupuestoService) {

	    this.service = service;
	    this.presupuestoService = presupuestoService;
	}

	/**
	 * Obtiene todas las solicitudes de presupuesto registradas.
	 *
	 * @return lista completa de solicitudes
	 */
	@GetMapping
	public ResponseEntity<List<SolicitudPresupuesto>> listar() {
		return ResponseEntity.ok(service.obtenerTodas());
	}

	/**
	 * Obtiene una solicitud concreta por su identificador.
	 *
	 * @param id identificador de la solicitud
	 * @return solicitud encontrada
	 */
	@GetMapping("/{id}")
	public ResponseEntity<SolicitudPresupuesto> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(service.obtenerPorId(id));
	}

	/**
	 * Crea una nueva solicitud de presupuesto.
	 *
	 * @param solicitud datos de la solicitud a crear
	 * @return solicitud creada
	 */
	@PostMapping
	public ResponseEntity<SolicitudPresupuesto> crear(@Valid @RequestBody SolicitudPresupuesto solicitud) {
		return ResponseEntity.ok(service.guardar(solicitud));
	}
	
	/**
	 * Consulta el presupuesto asociado a una solicitud.
	 *
	 * @param id identificador de la solicitud
	 * @return presupuesto asociado
	 */
	@GetMapping("/{id}/presupuesto")
	public ResponseEntity<Presupuesto> obtenerPresupuesto(
	        @PathVariable Long id) {

	    return ResponseEntity.ok(
	            presupuestoService.obtenerPorSolicitud(id));
	}
	
	/**
	 * Consulta las solicitudes pendientes de presupuestar.
	 *
	 * @return lista de solicitudes pendientes
	 */
	@GetMapping("/pendientes")
	public ResponseEntity<List<SolicitudPresupuesto>> obtenerPendientes() {

	    return ResponseEntity.ok(
	            service.obtenerPendientes()
	    );
	}
	
	/**
	 * Inicia la revisión de una solicitud pendiente.
	 *
	 * @param id identificador de la solicitud
	 * @return solicitud actualizada
	 */
	@PutMapping("/{id}/revisar")
	public ResponseEntity<SolicitudPresupuesto> iniciarRevision(
	        @PathVariable Long id) {

	    return ResponseEntity.ok(
	            service.iniciarRevision(id));
	}
	
}