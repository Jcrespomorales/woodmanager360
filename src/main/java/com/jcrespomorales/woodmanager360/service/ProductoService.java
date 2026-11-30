package com.jcrespomorales.woodmanager360.service;
import com.jcrespomorales.woodmanager360.exception.RecursoNoEncontradoException;

import java.util.List;

import org.springframework.stereotype.Service;

import com.jcrespomorales.woodmanager360.entity.Producto;
import com.jcrespomorales.woodmanager360.repository.ProductoRepository;

@Service
public class ProductoService {

	private final ProductoRepository productoRepository;

	public ProductoService(ProductoRepository productoRepository) {
		this.productoRepository = productoRepository;
	}

	public List<Producto> obtenerTodos() {
		return productoRepository.findAll();
	}

	public Producto guardar(Producto producto) {
		return productoRepository.save(producto);
	}

	public Producto obtenerPorId(Long id) {
		return productoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
	}

}