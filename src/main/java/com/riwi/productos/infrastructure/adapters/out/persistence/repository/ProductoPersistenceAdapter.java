package com.riwi.productos.infrastructure.adapters.out.persistence.repository;

import com.riwi.productos.application.ports.out.ProductoRepositoryPort;
import com.riwi.productos.domain.model.Producto;
import com.riwi.productos.infrastructure.adapters.out.persistence.entity.ProductoEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductoPersistenceAdapter implements ProductoRepositoryPort {

    private final SpringDataProductoRepository jpaRepository;

    @Override
    public Producto guardar(Producto producto) {
        ProductoEntity entity = toEntity(producto);
        ProductoEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Producto> buscarPorId(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Producto> listarTodos() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void eliminarPorID(Long id) {
        jpaRepository.deleteById(id);
    }

    private ProductoEntity toEntity(Producto p) {
        return ProductoEntity.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .precio(p.getPrecio())
                .stock(p.getStock())
                .imagen(p.getImagen())
                .estado(p.getEstado())
                .fechaCreacion(p.getFechaCreacion())
                .fechaActualizacion(p.getFechaActualizacion())
                .build();
    }

    private Producto toDomain(ProductoEntity e) {
        return Producto.builder()
                .id(e.getId())
                .nombre(e.getNombre())
                .descripcion(e.getDescripcion())
                .precio(e.getPrecio())
                .stock(e.getStock())
                .imagen(e.getImagen())
                .estado(e.getEstado())
                .fechaCreacion(e.getFechaCreacion())
                .fechaActualizacion(e.getFechaActualizacion())
                .build();
    }
}