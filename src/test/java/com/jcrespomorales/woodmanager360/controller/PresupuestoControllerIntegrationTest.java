package com.jcrespomorales.woodmanager360.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;


import org.springframework.http.MediaType;



@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PresupuestoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    


    /**
     * Comprueba que consultar un presupuesto inexistente
     * devuelve HTTP 404.
     */
    @Test
    void obtenerPresupuestoInexistenteDevuelve404() throws Exception {

        mockMvc.perform(get("/api/presupuestos/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Presupuesto no encontrado"));
    }
    
    /**
     * Comprueba que un presupuesto con precio negativo
     * devuelve HTTP 400 Bad Request.
     */
    @Test
    void crearPresupuestoConPrecioNegativoDevuelve400() throws Exception {

        String json = """
            {
                "solicitud": {
                    "id": 1
                },
                "precio": -500.00
            }
            """;

        mockMvc.perform(post("/api/presupuestos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }
    
}