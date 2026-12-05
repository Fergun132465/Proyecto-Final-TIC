# Infraestructura local

Docker Compose define PostgreSQL para persistencia y n8n como servicio opcional bajo el perfil `automation`. La base PostgreSQL se crea en el primer inicio del volumen; cambios posteriores de esquema corresponderán a Flyway desde el backend.

Las credenciales del archivo `.env.example` son solo valores locales de ejemplo. Cámbialas antes de cualquier uso compartido.
