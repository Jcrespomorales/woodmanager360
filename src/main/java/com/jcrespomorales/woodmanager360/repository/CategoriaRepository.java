package com.jcrespomorales.woodmanager360.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jcrespomorales.woodmanager360.entity.Categoria;

public interface CategoriaRepository
        extends JpaRepository<Categoria, Long> {

}
