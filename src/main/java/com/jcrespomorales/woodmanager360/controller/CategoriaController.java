package com.jcrespomorales.woodmanager360.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.jcrespomorales.woodmanager360.entity.Categoria;
import com.jcrespomorales.woodmanager360.service.CategoriaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

	private final CategoriaService categoriaService;

	public CategoriaController(CategoriaService categoriaService) {
		this.categoriaService = categoriaService;
	}

	@GetMapping
	public ResponseEntity<List<Categoria>> listar() {
		return ResponseEntity.ok(categoriaService.obtenerTodas());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Categoria> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(categoriaService.obtenerPorId(id));
	}

	@PostMapping
	public ResponseEntity<Categoria> crear(@Valid @RequestBody Categoria categoria) {
		return ResponseEntity.ok(categoriaService.guardar(categoria));
	}

}