package com.jcrespomorales.woodmanager360.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.jcrespomorales.woodmanager360.dto.RegistroUsuarioDTO;
import com.jcrespomorales.woodmanager360.entity.Rol;
import com.jcrespomorales.woodmanager360.entity.Usuario;
import com.jcrespomorales.woodmanager360.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public UsuarioService(
	        UsuarioRepository usuarioRepository,
	        PasswordEncoder passwordEncoder) {

	    this.usuarioRepository = usuarioRepository;
	    this.passwordEncoder = passwordEncoder;
	}

	// ==============================
	// ===== Registrar usuario ======
	// ==============================

	public Usuario registrarUsuario(RegistroUsuarioDTO dto) {

		if (usuarioRepository.existsByEmail(dto.getEmail())) {
			throw new RuntimeException("El email ya existe");
		}

		Usuario usuario = new Usuario();

		usuario.setNombre(dto.getNombre());
		usuario.setApellidos(dto.getApellidos());
		usuario.setEmail(dto.getEmail());
		// Codifica la contraseña antes de almacenarla
		usuario.setPassword(
		        passwordEncoder.encode(dto.getPassword())
		);
		usuario.setTelefono(dto.getTelefono());

		usuario.setRol(Rol.USUARIO);

		usuario.setFechaRegistro(LocalDateTime.now());

		usuario.setActivo(true);

		return usuarioRepository.save(usuario);

	}
	
	
    //==============================
    //======= Login usuario ========
    //==============================
	
	public Usuario login(String email, String password) {

	    Usuario usuario = usuarioRepository.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

	 // Comprueba la contraseña utilizando BCrypt
	    if (!passwordEncoder.matches(password, usuario.getPassword())) {
	        throw new RuntimeException("Credenciales incorrectas");
	    }

	    return usuario;
	}
	
}