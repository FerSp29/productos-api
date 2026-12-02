package com.riwi.productos.application.ports.out;

public interface AlmacenamientoImagenPort {
    String subirImagen(String nombreOriginal, String contentType, byte[] contenido);
    byte[] descargarImagen(String nombreArchivo);
    void eliminarImagen(String nombreArchivo);
}