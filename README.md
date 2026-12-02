# Productos API - Arquitectura Hexagonal

API REST en Spring Boot (Java 17) con Arquitectura Hexagonal, PostgreSQL y Azure Blob Storage para gestión de productos e imágenes.

## Variables de entorno requeridas
- `DB_URL` (default: `jdbc:postgresql://localhost:5432/productos_db`)
- `DB_USERNAME` (default: `postgres`)
- `DB_PASSWORD` (default: `postgres`)
- `AZURE_STORAGE_CONNECTION_STRING` (obligatoria)
- `AZURE_STORAGE_CONTAINER_NAME` (default: `productos-imagenes`)
