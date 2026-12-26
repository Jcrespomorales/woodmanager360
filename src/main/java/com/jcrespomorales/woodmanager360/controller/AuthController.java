package com.jcrespomorales.woodmanager360.controller;

import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import com.jcrespomorales.woodmanager360.dto.RegistroUsuarioDTO;
import com.jcrespomorales.woodmanager360.entity.Usuario;
import com.jcrespomorales.woodmanager360.service.UsuarioService;
import com.jcrespomorales.woodmanager360.dto.LoginUsuarioDTO;
import com.jcrespomorales.woodmanager360.dto.UsuarioRespuestaDTO;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final UsuarioService usuarioService;

	public AuthController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@PostMapping("/register")
	public ResponseEntity<UsuarioRespuestaDTO> register(@Valid @RequestBody RegistroUsuarioDTO dto) {
		// Valida el payload de entrada y delega el alta de usuario a la capa de servicio.
		Usuario usuario = usuarioService.registrarUsuario(dto);

		return ResponseEntity.ok(
			    new UsuarioRespuestaDTO(usuario)
			);
	}

	@PostMapping("/login")
	public ResponseEntity<UsuarioRespuestaDTO> login(@RequestBody LoginUsuarioDTO dto) {
		// Autentica las credenciales en el servicio y devuelve los datos del usuario autenticado.
		Usuario usuario = usuarioService.login(dto.getEmail(), dto.getPassword());

		return ResponseEntity.ok(
			    new UsuarioRespuestaDTO(usuario)
			);
	}
}