package com.riwi.productos.application.ports.in;

import com.riwi.productos.domain.model.Producto;
import java.util.List;

public interface ProductoUseCase {
    Producto crear(Producto producto);
    Producto obtenerPorId(Long id);
    List<Producto> listarTodos();
    Producto actualizar(Long id, Producto producto);
    void eliminar(Long id);

    // Gestión de las imagenes
    Producto cargarOActualizarImagen(Long id, String nombreOriginal, String contentType, byte[] contenido);
    byte[] consultarImagen(Long id);
    String obtenerContentTypeImagen(Long id);
}