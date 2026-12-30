package com.jcrespomorales.woodmanager360;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

import com.jcrespomorales.woodmanager360.service.PresupuestoService;
import com.jcrespomorales.woodmanager360.entity.Categoria;
import com.jcrespomorales.woodmanager360.entity.EstadoPresupuesto;
import com.jcrespomorales.woodmanager360.entity.EstadoSolicitud;
import com.jcrespomorales.woodmanager360.entity.Presupuesto;
import com.jcrespomorales.woodmanager360.entity.Rol;
import com.jcrespomorales.woodmanager360.entity.SolicitudPresupuesto;
import com.jcrespomorales.woodmanager360.entity.Usuario;
import com.jcrespomorales.woodmanager360.repository.CategoriaRepository;
import com.jcrespomorales.woodmanager360.repository.PresupuestoRepository;
import com.jcrespomorales.woodmanager360.repository.SolicitudPresupuestoRepository;
import com.jcrespomorales.woodmanager360.repository.UsuarioRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PresupuestoIntegrationTest {

    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private SolicitudPresupuestoRepository solicitudRepository;

    @Autowired
    private PresupuestoRepository presupuestoRepository;
    
    @Autowired
    private PresupuestoService presupuestoService;

    /**
     * Comprueba que JPA puede guardar una entidad
     * en la base de datos de pruebas.
     */
    @Test
    void guardarCategoriaEnBaseDeDatos() {

        // ARRANGE
        Categoria categoria = new Categoria();
        categoria.setNombre("Categoria Test");
        categoria.setDescripcion("Prueba de integración");

        // ACT
        Categoria guardada = categoriaRepository.save(categoria);

        // ASSERT
        assertNotNull(guardada.getId());
        assertEquals("Categoria Test", guardada.getNombre());
    }
    
    /**
     * Comprueba la relación entre solicitud y presupuesto.
     */
    @Test
    void guardarPresupuestoConSolicitud() {

        // ARRANGE: crear usuario de prueba
        Usuario usuario = new Usuario();
        usuario.setNombre("Jose");
        usuario.setApellidos("Prueba");
        usuario.setEmail("testintegracion@example.com");
        usuario.setPassword("hash_de_prueba");
        usuario.setRol(Rol.USUARIO);
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setActivo(true);

        usuario = usuarioRepository.save(usuario);

        // Crear solicitud asociada al usuario
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setUsuario(usuario);
        solicitud.setTipoTrabajo("Armario empotrado");
        solicitud.setDescripcion("Armario de madera a medida");
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setFechaSolicitud(LocalDateTime.now());

        solicitud = solicitudRepository.save(solicitud);

        // Crear presupuesto asociado a la solicitud
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setSolicitud(solicitud);
        presupuesto.setPrecio(new BigDecimal("1500.00"));
        presupuesto.setEstado(EstadoPresupuesto.PENDIENTE_RESPUESTA);
        presupuesto.setFechaCreacion(LocalDateTime.now());

        // ACT
        Presupuesto guardado = presupuestoRepository.save(presupuesto);

        // ASSERT
        assertNotNull(guardado.getId());

        assertEquals(
                solicitud.getId(),
                guardado.getSolicitud().getId());

        assertEquals(
                new BigDecimal("1500.00"),
                guardado.getPrecio());
    }
    
    /**
     * Comprueba que aceptar un presupuesto actualiza
     * los estados del presupuesto y de su solicitud.
     */
    @Test
    void aceptarPresupuestoActualizaEstados() {

        // ARRANGE: crear usuario de prueba
        Usuario usuario = new Usuario();
        usuario.setNombre("Jose");
        usuario.setApellidos("Prueba");
        usuario.setEmail("test-" + UUID.randomUUID() + "@example.com");
        usuario.setPassword("hash_de_prueba");
        usuario.setRol(Rol.USUARIO);
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setActivo(true);

        usuario = usuarioRepository.save(usuario);

        // Crear solicitud
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setUsuario(usuario);
        solicitud.setTipoTrabajo("Armario empotrado");
        solicitud.setDescripcion("Armario personalizado para dormitorio");
        solicitud.setEstado(EstadoSolicitud.PRESUPUESTADA);
        solicitud.setFechaSolicitud(LocalDateTime.now());

        solicitud = solicitudRepository.save(solicitud);

        // Crear presupuesto pendiente
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setSolicitud(solicitud);
        presupuesto.setPrecio(new BigDecimal("1500.00"));
        presupuesto.setEstado(EstadoPresupuesto.PENDIENTE_RESPUESTA);
        presupuesto.setFechaCreacion(LocalDateTime.now());

        presupuesto = presupuestoRepository.save(presupuesto);

        // ACT: aceptar presupuesto
        presupuestoService.aceptar(presupuesto.getId());

        // ASSERT: consultar estados
        Presupuesto actualizado = presupuestoRepository
                .findById(presupuesto.getId())
                .orElseThrow();

        SolicitudPresupuesto solicitudActualizada = solicitudRepository
                .findById(solicitud.getId())
                .orElseThrow();

        assertEquals(
                EstadoPresupuesto.ACEPTADO,
                actualizado.getEstado());

        assertEquals(
                EstadoSolicitud.ACEPTADA,
                solicitudActualizada.getEstado());
    }
    
    /**
     * Comprueba que no se pueden crear dos presupuestos
     * asociados a una misma solicitud.
     */
    @Test
    void noPermitirPresupuestosDuplicados() {

        // ARRANGE: crear usuario
        Usuario usuario = new Usuario();
        usuario.setNombre("Jose");
        usuario.setApellidos("Prueba");
        usuario.setEmail("test-" + UUID.randomUUID() + "@example.com");
        usuario.setPassword("hash_de_prueba");
        usuario.setRol(Rol.USUARIO);
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setActivo(true);

        usuario = usuarioRepository.save(usuario);

        // Crear solicitud
        SolicitudPresupuesto solicitud = new SolicitudPresupuesto();
        solicitud.setUsuario(usuario);
        solicitud.setTipoTrabajo("Armario empotrado");
        solicitud.setDescripcion("Armario personalizado para dormitorio");
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setFechaSolicitud(LocalDateTime.now());

        solicitud = solicitudRepository.save(solicitud);

        // Crear primer presupuesto
        Presupuesto presupuesto1 = new Presupuesto();
        presupuesto1.setSolicitud(solicitud);
        presupuesto1.setPrecio(new BigDecimal("1500.00"));

        presupuestoService.crear(presupuesto1);

        // Preparar segundo presupuesto para la misma solicitud
        Presupuesto presupuesto2 = new Presupuesto();
        presupuesto2.setSolicitud(solicitud);
        presupuesto2.setPrecio(new BigDecimal("1800.00"));

        // ACT + ASSERT: comprobar que se rechaza el duplicado
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> presupuestoService.crear(presupuesto2)
        );

        assertEquals(
                "La solicitud ya tiene un presupuesto",
                excepcion.getMessage()
        );
    }

}