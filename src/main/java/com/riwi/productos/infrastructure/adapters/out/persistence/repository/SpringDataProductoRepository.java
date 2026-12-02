package com.riwi.productos.infrastructure.adapters.out.persistence.repository;

import com.riwi.productos.infrastructure.adapters.out.persistence.entity.ProductoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductoRepository extends JpaRepository<ProductoEntity, Long> {
}