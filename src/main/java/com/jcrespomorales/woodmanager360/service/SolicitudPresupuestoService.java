package com.jcrespomorales.woodmanager360.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.jcrespomorales.woodmanager360.entity.SolicitudPresupuesto;
import com.jcrespomorales.woodmanager360.exception.RecursoNoEncontradoException;
import com.jcrespomorales.woodmanager360.repository.SolicitudPresupuestoRepository;

@Service
public class SolicitudPresupuestoService {

	private final SolicitudPresupuestoRepository repository;

	public SolicitudPresupuestoService(SolicitudPresupuestoRepository repository) {
		this.repository = repository;
	}

	public List<SolicitudPresupuesto> obtenerTodas() {
		return repository.findAll();
	}

	public SolicitudPresupuesto obtenerPorId(Long id) {
		return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada"));
	}

	public SolicitudPresupuesto guardar(SolicitudPresupuesto solicitud) {
		solicitud.setFechaSolicitud(LocalDateTime.now());
		solicitud.setEstado("PENDIENTE");
		return repository.save(solicitud);
	}
}