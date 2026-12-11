# TeqRuta - Sistema de Registro y Gestion de Traslados en Terreno

Empresa: TEQMED SpA - Concepcion, Chile  
Asignatura: Desarrollo de Aplicaciones Moviles (DSY1105) - Examen Transversal (Hito 3)  
Arquitectura: Android Nativo (Kotlin, Jetpack Compose, MVVM, Room 2.7.2, DataStore, Retrofit) + API REST (Spring Boot 3 + PostgreSQL en Docker)

## Datos de la Entrega y Equipo
- Asignatura: Desarrollo de Aplicaciones Moviles (DSY1105)
- Evaluacion: Examen Transversal / Hito 3
- Estudiantes:
  - Carlos Ortega
  - Juan Arriagada
  - Jorge Morales
- Planificacion del Proyecto (Trello / Gestion agil): [Ingresar enlace al tablero Trello]

## 1. Descripcion del Proyecto

TeqRuta es una aplicacion movil Android desarrollada para registrar, calcular costos y auditar los traslados que realizan los tecnicos de mantenimiento de equipamiento medico de TEQMED SpA.

Opera con arquitectura **Offline-First** conectada de extremo a extremo (End-to-End) a una **API REST en Kotlin + Spring Boot + PostgreSQL (Docker)**:
- Autenticacion, catalogos dinamicos (destinos, peajes por tramo, vehiculos disponibles) y ciclo de vida completo de traslados sincronizados con la API REST.
- Persistencia local en SQLite (**Room**) y **DataStore** para operar incluso sin cobertura en terreno.

## 2. Credenciales de Prueba

La base de datos de PostgreSQL (`backend/`) y Room se inicializan con los siguientes usuarios (contrasena: `1`):

| Rol | Correo / RUT | Contrasena | Funcionalidades |
| :--- | :--- | :--- | :--- |
| Tecnico | `tecnico@teqmed.cl` (`12345678-9`) | `1` | Iniciar viaje con catalogos desde API, odometro inicial, finalizar viaje con odometro final, peajes del tramo, camara y GPS. |
| Jefe de Operaciones | `jefe@teqmed.cl` (`98765432-1`) | `1` | Bandeja de auditoria, filtro de traslados con desviacion, aprobacion y ajuste a kilometraje oficial. |

## 3. Como Levantar el Backend API REST (Docker)

Requisitos: Docker Desktop abierto y en ejecucion.

```powershell
cd backend
docker compose up -d
```

Servicios levantados:
- **API REST (Spring Boot):** `http://localhost:9090/api/`
- **Documentacion Swagger UI:** `http://localhost:9090/swagger-ui.html`
- **Base de datos PostgreSQL:** `127.0.0.1:5433` · BD: `teqruta_db` · Usuario: `teqruta_user`

Configuracion de red en [RetrofitClient.kt](app/src/main/java/com/example/teqruta/data/remote/RetrofitClient.kt):
- **Emulador Android Studio:** conecta automaticamente por `http://10.0.2.2:9090/api/`.
- **Dispositivo fisico por USB:** ejecutar `adb reverse tcp:9090 tcp:9090` para enlazar `127.0.0.1:9090`.

## 4. Arquitectura de Software: Patron MVVM

- **Capa Modelo (`data/`):**
  - Entidades Room: `Usuario`, `Vehiculo`, `Destino`, `Traslado`.
  - Red (`data/remote/`): `RetrofitClient`, `TeqRutaApiService`, `RemoteDtos`.
  - Repositorio (`TrasladoRepository`): sincroniza catalogos/traslados con la API y centraliza la formula de costos (`$150 CLP/km` + `$2.200 CLP/peaje`).
  - Sesion (`SessionDataStore`): persistencia de sesion activa con DataStore.
- **Capa ViewModel (`ui/viewmodel/`):** `AuthViewModel` y `TrasladoViewModel` con `StateFlow`.
- **Capa Vista (`ui/screens/`):** Jetpack Compose con Material Design 3 y animaciones.

## 5. Recursos Nativos del Dispositivo

1. **Camara Fotografica:** Captura de respaldo del odometro del vehiculo mediante `ActivityResultContracts.TakePicturePreview`.
2. **Geolocalizacion GPS:** Obtencion de coordenadas geograficas de llegada mediante `LocationManager` y permisos en tiempo de ejecucion (enviadas a la API al finalizar el traslado).

## 6. Pruebas Unitarias (5 Unit Tests)

Ubicadas en `app/src/test/java/com/example/teqruta/TrasladoUnitTest.kt`:
1. Calculo de costos corporativos (`$150/km` + `$2.200/peaje`).
2. Validacion de odometro de llegada vs salida.
3. Deteccion de desviacion de ruta respecto al kilometraje oficial.
4. Mapeo de DTO de la API REST a entidad local Room.
5. Ciclo de estado del traslado (`EN_CURSO` -> `PENDIENTE`).

Ejecucion por terminal:
```powershell
.\gradlew :app:testDebugUnitTest --tests "com.example.teqruta.TrasladoUnitTest"
```

## 7. APK Release Firmado

El APK firmado de distribucion academica se genera en modo `release` y queda disponible en:
`app/release/app-release.apk`
