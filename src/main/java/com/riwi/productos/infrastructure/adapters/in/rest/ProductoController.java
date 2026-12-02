package com.riwi.productos.infrastructure.adapters.in.rest;

import com.riwi.productos.application.ports.in.ProductoUseCase;
import com.riwi.productos.domain.model.Producto;
import com.riwi.productos.infrastructure.adapters.in.rest.dto.ProductoRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoUseCase productoUseCase;

    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody ProductoRequest request) {
        Producto nuevo = Producto.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .precio(request.getPrecio())
                .stock(request.getStock())
                .estado(request.getEstado())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(productoUseCase.crear(nuevo));
    }

    @GetMapping
    public ResponseEntity<List<Producto>> listarTodos() {
        return ResponseEntity.ok(productoUseCase.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(productoUseCase.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        Producto actualizado = Producto.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .precio(request.getPrecio())
                .stock(request.getStock())
                .estado(request.getEstado())
                .build();
        return ResponseEntity.ok(productoUseCase.actualizar(id, actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoUseCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Producto> cargarImagen(@PathVariable Long id, @RequestPart("archivo") MultipartFile archivo) throws IOException {
        Producto actualizado = productoUseCase.cargarOActualizarImagen(
                id,
                archivo.getOriginalFilename(),
                archivo.getContentType(),
                archivo.getBytes()
        );
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Producto> reemplazarImagen(@PathVariable Long id, @RequestPart("archivo") MultipartFile archivo) throws IOException {
        Producto actualizado = productoUseCase.cargarOActualizarImagen(
                id,
                archivo.getOriginalFilename(),
                archivo.getContentType(),
                archivo.getBytes()
        );
        return ResponseEntity.ok(actualizado);
    }

    @GetMapping("/{id}/imagen")
    public ResponseEntity<byte[]> consultarImagen(@PathVariable Long id) {
        byte[] imagenBytes = productoUseCase.consultarImagen(id);
        String contentType = productoUseCase.obtenerContentTypeImagen(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(imagenBytes);
    }
}