package com.riwi.productos.application.ports.out;

import com.riwi.productos.domain.model.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoRepositoryPort {
    Producto guardar(Producto producto);
    Optional<Producto> buscarPorId(Long id);
    List<Producto> listarTodos();
    void eliminarPorID(Long id);
}