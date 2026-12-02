package com.riwi.productos.infrastructure.adapters.out.storage;

import com.azure.core.util.BinaryData;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.riwi.productos.application.ports.out.AlmacenamientoImagenPort;
import com.riwi.productos.domain.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AzureBlobStorageAdapter implements AlmacenamientoImagenPort {

    private final BlobContainerClient containerClient;

    @Override
    public String subirImagen(String nombreOriginal, String contentType, byte[] contenido) {
        String extension = "";
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
        }
        String nombreUnico = UUID.randomUUID() + extension;

        BlobClient blobClient = containerClient.getBlobClient(nombreUnico);
        blobClient.upload(BinaryData.fromBytes(contenido), true);
        blobClient.setHttpHeaders(new BlobHttpHeaders().setContentType(contentType));

        return nombreUnico;
    }

    @Override
    public byte[] descargarImagen(String nombreArchivo) {
        BlobClient blobClient = containerClient.getBlobClient(nombreArchivo);
        if (!blobClient.exists()) {
            throw new RecursoNoEncontradoException("La imagen no existe en el almacenamiento.");
        }
        return blobClient.downloadContent().toBytes();
    }

    @Override
    public void eliminarImagen(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) return;
        BlobClient blobClient = containerClient.getBlobClient(nombreArchivo);
        if (blobClient.exists()) {
            blobClient.delete();
        }
    }
}