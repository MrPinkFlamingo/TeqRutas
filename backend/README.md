# TeqRuta Backend API (TEQMED SpA)

API REST desarrollada en **Kotlin** con **Spring Boot 3** y base de datos **PostgreSQL** para la aplicación móvil Android **TeqRutas**.

---

## 🚀 Cómo Ejecutar con Docker

Asegúrate de tener Docker Desktop abierto y en la terminal ejecuta:

```bash
cd backend
docker compose up --build
```

Esto levantará automáticamente dos contenedores:
1. **`teqruta-postgres`**: Base de datos PostgreSQL 16 en el puerto `5433` (para no chocar con el 5432 de cuchau).
2. **`teqruta-api`**: La API REST compilada en el puerto `9090` (para dejar libres el 8080 y del 8081 al 8086 de cuchau).

Para detener los contenedores:
```bash
docker compose down
```

---

## 📖 Documentación Interactiva (Swagger / OpenAPI)

Una vez que la API esté corriendo, abre en tu navegador:

👉 **[http://localhost:9090/swagger-ui.html](http://localhost:9090/swagger-ui.html)**

Desde ahí puedes probar todos los endpoints interactivamente con datos reales.

---

## 📱 Conexión desde la App Android

- **Desde el Emulador de Android Studio**:
  La IP del host es `10.0.2.2`:
  ```text
  BASE_URL = "http://10.0.2.2:9090/api/"
  ```
- **Desde un Dispositivo Físico (WiFi)**:
  Usa la IP local de tu computador en la red (ejemplo `192.168.1.15`):
  ```text
  BASE_URL = "http://192.168.1.15:9090/api/"
  ```

---

## 👥 Usuarios de Prueba Precargados

Al iniciar por primera vez, la base de datos se auto-puebla con los siguientes usuarios:

| Rol | RUT | Correo / Credencial | Contraseña | Nombre |
|---|---|---|---|---|
| **TÉCNICO** | `12345678-9` | `tecnico@teqmed.cl` | `1` | Juan Pérez |
| **JEFE** | `98765432-1` | `jefe@teqmed.cl` | `1` | María González |

---

## 📋 Resumen de Endpoints Principales

### 1. Autenticación
- `POST /api/auth/login`: Login con RUT o correo y contraseña.
- `GET /api/auth/usuarios`: Listado de usuarios activos.

### 2. Catálogos
- `GET /api/vehiculos/disponibles`: Vehículos disponibles para asignar.
- `GET /api/destinos/activos`: Destinos (clínicas/hospitales) con sus distancias oficiales en km.

### 3. Traslados (Técnico y Jefe)
- `GET /api/traslados/tecnico/{tecnicoId}`: Historial del técnico.
- `GET /api/traslados/tecnico/{tecnicoId}/activo`: Viaje actualmente en curso.
- `POST /api/traslados`: Iniciar un nuevo viaje (valida que no haya otro activo).
- `PUT /api/traslados/{id}/finalizar`: Finalizar con odómetro de llegada, peajes y justificación.
- `GET /api/traslados/pendientes`: Bandeja del jefe (todos los pendientes).
- `GET /api/traslados/desviaciones`: Bandeja del jefe (alertas con desvío justificado).
- `PUT /api/traslados/{id}/aprobar`: Jefe aprueba los kilómetros declarados.
- `PUT /api/traslados/{id}/ajustar`: Jefe ajusta a los kilómetros oficiales del tramo.
- `POST /api/traslados/sync`: Sincronización en lote para modo Offline-First.
