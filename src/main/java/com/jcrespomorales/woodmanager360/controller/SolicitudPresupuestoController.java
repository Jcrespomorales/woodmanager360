package com.jcrespomorales.woodmanager360.controller;

import java.util.List;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.jcrespomorales.woodmanager360.entity.SolicitudPresupuesto;
import com.jcrespomorales.woodmanager360.service.SolicitudPresupuestoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudPresupuestoController {

	private final SolicitudPresupuestoService service;

	public SolicitudPresupuestoController(SolicitudPresupuestoService service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<List<SolicitudPresupuesto>> listar() {
		return ResponseEntity.ok(service.obtenerTodas());
	}

	@GetMapping("/{id}")
	public ResponseEntity<SolicitudPresupuesto> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(service.obtenerPorId(id));
	}

	@PostMapping
	public ResponseEntity<SolicitudPresupuesto> crear(@Valid @RequestBody SolicitudPresupuesto solicitud) {
		return ResponseEntity.ok(service.guardar(solicitud));
	}
}