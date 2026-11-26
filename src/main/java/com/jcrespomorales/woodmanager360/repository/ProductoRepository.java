package com.jcrespomorales.woodmanager360.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jcrespomorales.woodmanager360.entity.Producto;

public interface ProductoRepository
        extends JpaRepository<Producto, Long> {

}