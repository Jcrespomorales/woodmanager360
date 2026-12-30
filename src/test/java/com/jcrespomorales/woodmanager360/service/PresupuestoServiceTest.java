package com.jcrespomorales.woodmanager360.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jcrespomorales.woodmanager360.dto.ActualizarPresupuestoDTO;
import com.jcrespomorales.woodmanager360.entity.*;
import com.jcrespomorales.woodmanager360.exception.RecursoNoEncontradoException;
import com.jcrespomorales.woodmanager360.repository.*;

@ExtendWith(MockitoExtension.class)
class PresupuestoServiceTest {

    @Mock
    private PresupuestoRepository presupuestoRepository;

    @Mock
    private SolicitudPresupuestoRepository solicitudRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PresupuestoService presupuestoService;

    /**
     * Comprueba que se crea un presupuesto correctamente.
     */
    @Test
    void crearPresupuestoCorrectamente() {

        // ARRANGE: preparar datos
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setId(1L);
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);

        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setSolicitud(solicitud);
        presupuesto.setPrecio(new BigDecimal("1500.00"));

        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));

        when(presupuestoRepository.existsBySolicitudId(1L))
                .thenReturn(false);

        when(presupuestoRepository.save(any(Presupuesto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: ejecutar método
        Presupuesto resultado = presupuestoService.crear(presupuesto);

        // ASSERT: comprobar resultados
        assertNotNull(resultado);

        assertEquals(
                EstadoPresupuesto.PENDIENTE_RESPUESTA,
                resultado.getEstado());

        assertEquals(
                EstadoSolicitud.PRESUPUESTADA,
                solicitud.getEstado());

        verify(presupuestoRepository, times(1))
                .save(presupuesto);
    }
    
    /**
     * Comprueba que no se pueden crear dos presupuestos
     * asociados a una misma solicitud.
     */
    @Test
    void noPermitirPresupuestosDuplicados() {

        // ARRANGE: preparar una solicitud existente
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setId(1L);
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);

        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setSolicitud(solicitud);
        presupuesto.setPrecio(new BigDecimal("1500.00"));

        // Simular que la solicitud existe
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));

        // Simular que ya existe un presupuesto
        when(presupuestoRepository.existsBySolicitudId(1L))
                .thenReturn(true);

        // ACT + ASSERT: comprobar que se lanza la excepción
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> presupuestoService.crear(presupuesto)
        );

        assertEquals(
                "La solicitud ya tiene un presupuesto",
                excepcion.getMessage()
        );

        // Verificar que no se guarda ningún presupuesto
        verify(presupuestoRepository, never())
                .save(any(Presupuesto.class));
    }
    
    /**
     * Comprueba que no se pueden crear presupuestos
     * con precios negativos, cero o nulos.
     */
    @Test
    void noPermitirPreciosInvalidos() {

        // ARRANGE: preparar una solicitud
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setId(1L);

        // Precios que deben rechazarse
        BigDecimal[] preciosInvalidos = {
                new BigDecimal("-100.00"),
                BigDecimal.ZERO,
                null
        };

        // ACT + ASSERT
        for (BigDecimal precio : preciosInvalidos) {

            Presupuesto presupuesto = new Presupuesto();
            presupuesto.setSolicitud(solicitud);
            presupuesto.setPrecio(precio);

            IllegalArgumentException excepcion = assertThrows(
                    IllegalArgumentException.class,
                    () -> presupuestoService.crear(presupuesto)
            );

            assertEquals(
                    "El precio debe ser mayor que cero",
                    excepcion.getMessage()
            );
        }

        // No debe guardarse ningún presupuesto
        verify(presupuestoRepository, never())
                .save(any(Presupuesto.class));
    }
    
    /**
     * Comprueba que no se puede crear un presupuesto
     * asociado a una solicitud inexistente.
     */
    @Test
    void noPermitirSolicitudInexistente() {

        // ARRANGE: preparar una solicitud inexistente
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setId(999L);

        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setSolicitud(solicitud);
        presupuesto.setPrecio(new BigDecimal("1500.00"));

        // Simular que la solicitud no existe
        when(solicitudRepository.findById(999L))
                .thenReturn(Optional.empty());

        // ACT + ASSERT: comprobar la excepción
        RecursoNoEncontradoException excepcion = assertThrows(
                RecursoNoEncontradoException.class,
                () -> presupuestoService.crear(presupuesto)
        );

        assertEquals(
                "Solicitud no encontrada",
                excepcion.getMessage()
        );

        // Verificar que no se guarda ningún presupuesto
        verify(presupuestoRepository, never())
                .save(any(Presupuesto.class));
    }
    
    /**
     * Comprueba que un presupuesto pendiente puede aceptarse
     * y que su solicitud también cambia de estado.
     */
    @Test
    void aceptarPresupuestoCorrectamente() {

        // ARRANGE: preparar solicitud
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setId(1L);
        solicitud.setEstado(EstadoSolicitud.PRESUPUESTADA);

        // Preparar presupuesto pendiente
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setId(1L);
        presupuesto.setSolicitud(solicitud);
        presupuesto.setEstado(EstadoPresupuesto.PENDIENTE_RESPUESTA);

        // Simular búsqueda del presupuesto
        when(presupuestoRepository.findById(1L))
                .thenReturn(Optional.of(presupuesto));

        // Simular guardado
        when(presupuestoRepository.save(any(Presupuesto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: aceptar presupuesto
        Presupuesto resultado = presupuestoService.aceptar(1L);

        // ASSERT: comprobar estados
        assertEquals(
                EstadoPresupuesto.ACEPTADO,
                resultado.getEstado());

        assertEquals(
                EstadoSolicitud.ACEPTADA,
                solicitud.getEstado());

        // Verificar persistencia
        verify(presupuestoRepository, times(1))
                .save(presupuesto);
    }
    
    /**
     * Comprueba que un presupuesto pendiente puede rechazarse
     * y que su solicitud cambia al estado RECHAZADA.
     */
    @Test
    void rechazarPresupuestoCorrectamente() {

        // ARRANGE: preparar solicitud
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setId(1L);
        solicitud.setEstado(EstadoSolicitud.PRESUPUESTADA);

        // Preparar presupuesto pendiente
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setId(1L);
        presupuesto.setSolicitud(solicitud);
        presupuesto.setEstado(EstadoPresupuesto.PENDIENTE_RESPUESTA);

        // Simular búsqueda del presupuesto
        when(presupuestoRepository.findById(1L))
                .thenReturn(Optional.of(presupuesto));

        // Simular guardado
        when(presupuestoRepository.save(any(Presupuesto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: rechazar presupuesto
        Presupuesto resultado = presupuestoService.rechazar(1L);

        // ASSERT: comprobar estados
        assertEquals(
                EstadoPresupuesto.RECHAZADO,
                resultado.getEstado());

        assertEquals(
                EstadoSolicitud.RECHAZADA,
                solicitud.getEstado());

        // Verificar persistencia
        verify(presupuestoRepository, times(1))
                .save(presupuesto);
    }
    
    /**
     * Comprueba que un presupuesto caducado no puede aceptarse.
     */
    @Test
    void noAceptarPresupuestoCaducado() {

        // ARRANGE: preparar solicitud
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setId(1L);
        solicitud.setEstado(EstadoSolicitud.PRESUPUESTADA);

        // Preparar presupuesto caducado
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setId(1L);
        presupuesto.setSolicitud(solicitud);
        presupuesto.setEstado(EstadoPresupuesto.PENDIENTE_RESPUESTA);

        // Fecha de validez anterior a hoy
        presupuesto.setFechaValidez(LocalDate.now().minusDays(1));

        // Simular búsqueda
        when(presupuestoRepository.findById(1L))
                .thenReturn(Optional.of(presupuesto));

        // Simular guardado
        when(presupuestoRepository.save(any(Presupuesto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: intentar aceptar
        Presupuesto resultado = presupuestoService.aceptar(1L);

        // ASSERT: comprobar caducidad
        assertEquals(
                EstadoPresupuesto.CADUCADO,
                resultado.getEstado());

        assertEquals(
                EstadoSolicitud.PRESUPUESTADA,
                solicitud.getEstado());

        verify(presupuestoRepository, times(1))
                .save(presupuesto);
    }
    
    /**
     * Comprueba que se puede actualizar un presupuesto
     * pendiente de respuesta.
     */
    @Test
    void actualizarPresupuestoCorrectamente() {

        // ARRANGE: preparar presupuesto pendiente
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setId(1L);
        presupuesto.setEstado(EstadoPresupuesto.PENDIENTE_RESPUESTA);
        presupuesto.setPrecio(new BigDecimal("1500.00"));

        // Preparar datos actualizados
        ActualizarPresupuestoDTO dto = new ActualizarPresupuestoDTO();
        dto.setPrecio(new BigDecimal("1800.00"));
        dto.setObservaciones("Presupuesto actualizado");
        dto.setFechaValidez(LocalDate.now().plusDays(30));

        // Simular búsqueda
        when(presupuestoRepository.findById(1L))
                .thenReturn(Optional.of(presupuesto));

        // Simular guardado
        when(presupuestoRepository.save(any(Presupuesto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: actualizar presupuesto
        Presupuesto resultado = presupuestoService.actualizar(1L, dto);

        // ASSERT: comprobar cambios
        assertEquals(
                new BigDecimal("1800.00"),
                resultado.getPrecio());

        assertEquals(
                "Presupuesto actualizado",
                resultado.getObservaciones());

        assertEquals(
                dto.getFechaValidez(),
                resultado.getFechaValidez());

        assertEquals(
                EstadoPresupuesto.PENDIENTE_RESPUESTA,
                resultado.getEstado());

        verify(presupuestoRepository, times(1))
                .save(presupuesto);
    }
    
    /**
     * Comprueba que un presupuesto rechazado
     * no puede aceptarse posteriormente.
     */
    @Test
    void noAceptarPresupuestoRechazado() {

        // ARRANGE: preparar presupuesto rechazado
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setId(1L);
        presupuesto.setEstado(EstadoPresupuesto.RECHAZADO);

        // Simular búsqueda
        when(presupuestoRepository.findById(1L))
                .thenReturn(Optional.of(presupuesto));

        // ACT + ASSERT: comprobar excepción
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> presupuestoService.aceptar(1L)
        );

        assertEquals(
                "El presupuesto no está pendiente de respuesta",
                excepcion.getMessage()
        );

        // Comprobar que no se guarda ningún cambio
        verify(presupuestoRepository, never())
                .save(any(Presupuesto.class));
    }
    
    /**
     * Comprueba que un presupuesto aceptado
     * no puede modificarse.
     */
    @Test
    void noModificarPresupuestoAceptado() {

        // ARRANGE: preparar presupuesto aceptado
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setId(1L);
        presupuesto.setEstado(EstadoPresupuesto.ACEPTADO);

        // Preparar datos de actualización
        ActualizarPresupuestoDTO dto = new ActualizarPresupuestoDTO();
        dto.setPrecio(new BigDecimal("2000.00"));
        dto.setObservaciones("Intento de modificación");
        dto.setFechaValidez(LocalDate.now().plusDays(30));

        // Simular búsqueda
        when(presupuestoRepository.findById(1L))
                .thenReturn(Optional.of(presupuesto));

        // ACT + ASSERT: comprobar excepción
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> presupuestoService.actualizar(1L, dto)
        );

        assertEquals(
                "Solo pueden modificarse presupuestos pendientes",
                excepcion.getMessage()
        );

        // Comprobar que no se guarda ningún cambio
        verify(presupuestoRepository, never())
                .save(any(Presupuesto.class));
    }
    
    /**
     * Comprueba que no se pueden crear presupuestos
     * con una fecha de validez anterior a hoy.
     */
    @Test
    void noPermitirFechaValidezPasada() {

        // ARRANGE: preparar solicitud
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setId(1L);

        // Preparar presupuesto con fecha pasada
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setSolicitud(solicitud);
        presupuesto.setPrecio(new BigDecimal("1500.00"));
        presupuesto.setFechaValidez(LocalDate.now().minusDays(1));

        // ACT + ASSERT: comprobar excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> presupuestoService.crear(presupuesto)
        );

        assertEquals(
                "La fecha de validez no puede ser anterior a hoy",
                excepcion.getMessage()
        );

        // Comprobar que no se guarda ningún presupuesto
        verify(presupuestoRepository, never())
                .save(any(Presupuesto.class));
    }
    
    /**
     * Comprueba que no se pueden generar presupuestos
     * para solicitudes con estados no permitidos.
     */
    @Test
    void noPresupuestarSolicitudesConEstadoInvalido() {

        // ARRANGE: preparar solicitud
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setId(1L);
        solicitud.setEstado(EstadoSolicitud.RECHAZADA);

        // Preparar presupuesto
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setSolicitud(solicitud);
        presupuesto.setPrecio(new BigDecimal("1500.00"));

        // Simular búsqueda de la solicitud
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));

        // ACT + ASSERT: comprobar excepción
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> presupuestoService.crear(presupuesto)
        );

        assertEquals(
                "La solicitud no admite nuevos presupuestos",
                excepcion.getMessage()
        );

        // Comprobar que no se guarda ningún presupuesto
        verify(presupuestoRepository, never())
                .save(any(Presupuesto.class));
    }
    
    

}