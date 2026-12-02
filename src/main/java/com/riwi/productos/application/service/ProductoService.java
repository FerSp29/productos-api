package com.riwi.productos.application.service;

import com.riwi.productos.application.ports.in.ProductoUseCase;
import com.riwi.productos.application.ports.out.AlmacenamientoImagenPort;
import com.riwi.productos.application.ports.out.ProductoRepositoryPort;
import com.riwi.productos.domain.exception.RecursoNoEncontradoException;
import com.riwi.productos.domain.exception.ReglaNegocioException;
import com.riwi.productos.domain.model.Producto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductoService implements ProductoUseCase {

    private final ProductoRepositoryPort repositoryPort;
    private final AlmacenamientoImagenPort almacenamientoPort;

    private static final long MAX_TAMANO_BYTES = 5L * 1024 * 1024; // 5 MB
    private static final Set<String> FORMATOS_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");

    @Override
    public Producto crear(Producto producto) {
        validarReglasNegocio(producto);
        if (producto.getEstado() == null) {
            producto.setEstado(true);
        }
        return repositoryPort.guardar(producto);
    }

    @Override
    public Producto obtenerPorId(Long id) {
        return repositoryPort.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con ID: " + id));
    }

    @Override
    public List<Producto> listarTodos() {
        return repositoryPort.listarTodos();
    }

    @Override
    public Producto actualizar(Long id, Producto datosNuevos) {
        Producto existente = obtenerPorId(id);
        validarReglasNegocio(datosNuevos);

        existente.setNombre(datosNuevos.getNombre());
        existente.setDescripcion(datosNuevos.getDescripcion());
        existente.setPrecio(datosNuevos.getPrecio());
        existente.setStock(datosNuevos.getStock());
        if (datosNuevos.getEstado() != null) {
            existente.setEstado(datosNuevos.getEstado());
        }

        return repositoryPort.guardar(existente);
    }

    @Override
    public void eliminar(Long id) {
        Producto existente = obtenerPorId(id);
        if (existente.getImagen() != null && !existente.getImagen().isBlank()) {
            almacenamientoPort.eliminarImagen(existente.getImagen());
        }
        repositoryPort.eliminarPorID(id);
    }

    @Override
    public Producto cargarOActualizarImagen(Long id, String nombreOriginal, String contentType, byte[] contenido) {
        Producto producto = obtenerPorId(id);
        validarImagen(contentType, contenido);

        if (producto.getImagen() != null && !producto.getImagen().isBlank()) {
            almacenamientoPort.eliminarImagen(producto.getImagen());
        }

        String nuevoNombreBlob = almacenamientoPort.subirImagen(nombreOriginal, contentType, contenido);
        producto.setImagen(nuevoNombreBlob);
        return repositoryPort.guardar(producto);
    }

    @Override
    public byte[] consultarImagen(Long id) {
        Producto producto = obtenerPorId(id);
        if (producto.getImagen() == null || producto.getImagen().isBlank()) {
            throw new RecursoNoEncontradoException("El producto no tiene una imagen asociada.");
        }
        return almacenamientoPort.descargarImagen(producto.getImagen());
    }

    @Override
    public String obtenerContentTypeImagen(Long id) {
        Producto producto = obtenerPorId(id);
        String img = producto.getImagen();
        if (img == null) return "application/octet-stream";
        if (img.endsWith(".png")) return "image/png";
        if (img.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }

    private void validarReglasNegocio(Producto p) {
        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new ReglaNegocioException("El nombre del producto es obligatorio.");
        }
        if (p.getPrecio() == null || p.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El precio debe ser mayor que cero.");
        }
        if (p.getStock() == null || p.getStock() < 0) {
            throw new ReglaNegocioException("El stock no puede ser negativo.");
        }
    }

    private void validarImagen(String contentType, byte[] contenido) {
        if (contenido == null || contenido.length == 0) {
            throw new ReglaNegocioException("Debe seleccionar una imagen válida.");
        }
        if (contenido.length > MAX_TAMANO_BYTES) {
            throw new ReglaNegocioException("La imagen supera el tamaño máximo permitido de 5 MB.");
        }
        if (contentType == null || !FORMATOS_PERMITIDOS.contains(contentType.toLowerCase())) {
            throw new ReglaNegocioException("Formato no permitido. Solo se aceptan JPG, PNG o WebP.");
        }
    }
}