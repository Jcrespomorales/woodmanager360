package com.jcrespomorales.woodmanager360.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Datos necesarios para actualizar un presupuesto.
 */
public class ActualizarPresupuestoDTO {

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal precio;

    private String observaciones;

    private LocalDate fechaValidez;

    // Constructor vacío
    public ActualizarPresupuestoDTO() {
    }

    // Getters y setters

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

    public LocalDate getFechaValidez() {
        return fechaValidez;
    }

    public void setFechaValidez(LocalDate fechaValidez) {
        this.fechaValidez = fechaValidez;
    }
}