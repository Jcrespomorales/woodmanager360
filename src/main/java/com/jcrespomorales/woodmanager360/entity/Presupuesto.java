package com.jcrespomorales.woodmanager360.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "presupuestos")
public class Presupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación 1:1 con la solicitud
    @NotNull
    @OneToOne
    @JoinColumn(name = "solicitud_id", nullable = false, unique = true)
    private SolicitudPresupuesto solicitud;

    // Importe del presupuesto
    @NotNull
    @DecimalMin(value = "0.01")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_validez")
    private LocalDate fechaValidez;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoPresupuesto estado = EstadoPresupuesto.PENDIENTE_RESPUESTA;

    public Presupuesto() {
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public SolicitudPresupuesto getSolicitud() {
		return solicitud;
	}

	public void setSolicitud(SolicitudPresupuesto solicitud) {
		this.solicitud = solicitud;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public void setPrecio(BigDecimal precio) {
		this.precio = precio;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}

	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}

	public void setFechaCreacion(LocalDateTime fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}

	public LocalDate getFechaValidez() {
		return fechaValidez;
	}

	public void setFechaValidez(LocalDate fechaValidez) {
		this.fechaValidez = fechaValidez;
	}

	public EstadoPresupuesto getEstado() {
	    return estado;
	}

	public void setEstado(EstadoPresupuesto estado) {
	    this.estado = estado;
	}

    
}
