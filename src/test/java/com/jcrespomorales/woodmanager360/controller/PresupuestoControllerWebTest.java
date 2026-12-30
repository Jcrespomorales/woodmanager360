package com.jcrespomorales.woodmanager360.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.jcrespomorales.woodmanager360.service.PresupuestoService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PresupuestoControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PresupuestoService presupuestoService;

    /**
     * Comprueba que un presupuesto duplicado
     * devuelve HTTP 409 Conflict.
     */
    @Test
    void crearPresupuestoDuplicadoDevuelve409() throws Exception {

        // Simular conflicto de negocio
        when(presupuestoService.crear(any()))
                .thenThrow(new IllegalStateException(
                        "La solicitud ya tiene un presupuesto"));

        String json = """
            {
                "solicitud": {
                    "id": 1
                },
                "precio": 1500.00
            }
            """;

        mockMvc.perform(post("/api/presupuestos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("La solicitud ya tiene un presupuesto"));
    }
}