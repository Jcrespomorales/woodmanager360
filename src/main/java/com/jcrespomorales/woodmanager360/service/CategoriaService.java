package com.jcrespomorales.woodmanager360.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.jcrespomorales.woodmanager360.entity.Categoria;
import com.jcrespomorales.woodmanager360.repository.CategoriaRepository;
import com.jcrespomorales.woodmanager360.exception.RecursoNoEncontradoException;

@Service
public class CategoriaService {

	private final CategoriaRepository categoriaRepository;

	public CategoriaService(CategoriaRepository categoriaRepository) {
		this.categoriaRepository = categoriaRepository;
	}

	public List<Categoria> obtenerTodas() {
		return categoriaRepository.findAll();
	}

	public Categoria obtenerPorId(Long id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrada"));
	}

	public Categoria guardar(Categoria categoria) {
		return categoriaRepository.save(categoria);
	}

}