package com.jcrespomorales.woodmanager360.controller;

import java.util.List;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.jcrespomorales.woodmanager360.entity.Producto;
import com.jcrespomorales.woodmanager360.service.ProductoService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/productos")
public class ProductoController {

	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	@GetMapping
	public ResponseEntity<List<Producto>> listar() {
		return ResponseEntity.ok(productoService.obtenerTodos());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(productoService.obtenerPorId(id));
	}

	@PostMapping
	public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
		return ResponseEntity.ok(productoService.guardar(producto));
	}
}