# TeqRuta

Aplicacion movil Android para el registro y control de traslados en terreno de TEQMED SpA (regiones del Biobio y La Araucania), desarrollada para la asignatura Desarrollo de Aplicaciones Moviles (DSY1105 - Duoc UC).

## Integrante
- Nicolas Ruiz

## Descripcion y funcionalidades

La app permite registrar los viajes tecnicos hacia clinicas, hospitales y centros de dialisis, calcular automaticamente el gasto en combustible y peajes, detectar desvios de kilometraje sobre el 20% respecto a la distancia oficial y respaldar cada visita con ubicacion GPS y foto del comprobante. Funciona con enfoque offline-first: los datos se guardan primero en Room (SQLite) y se sincronizan con el backend cuando hay conexion.

### Pantallas y flujos implementados
- **Login, registro y recuperacion de clave:** inicio de sesion, creacion de cuentas nuevas y recuperacion de contrasena mediante codigo de 6 digitos contra `ms-usuarios`.
- **Perfil de usuario:** edicion de nombre, telefono, cargo, contrasena y foto de perfil usando camara o galeria.
- **Roles con permisos diferenciados:**
  - `Tecnico`: registra traslados, consulta el historial y edita su perfil.
  - `Jefe Tecnico`: registra traslados, valida u observa viajes con desviacion, puede eliminar registros y revisar reportes de costos.
  - `Finanzas`: consulta el historial y accede al reporte de costos en CLP, UF y USD.
  - `Administrador`: acceso completo, incluyendo tarifas, catastro de clinicas y gestion de roles de usuarios.
- **Registro de traslados:** seleccion de destino y vehiculo (empresa o particular), validacion de horarios y kilometraje, captura de GPS, foto persistente con `FileProvider` y consulta de clima en ruta.
- **Historial y detalle:** busqueda y filtros por estado, sincronizacion en lote de traslados pendientes y pantalla de detalle por ID.
- **Costos y tarifas:** resumen de gastos por cliente, tecnico y vehiculo, conversion a UF/USD, ajuste de tarifa y CRUD de destinos.

### Tecnologias principales
- **Android:** Kotlin, Jetpack Compose, Material 3, Navigation Compose, WindowSizeClass, Room, DataStore Preferences, Retrofit + Gson, Coil, FusedLocationProviderClient.
- **Backend:** Java 21, Spring Boot 3.4, Spring Data JPA, H2 / MySQL y Swagger (OpenAPI).
- **Pruebas:** JUnit 5, Kotest, MockK, Coroutines Test, Compose UI Test y JaCoCo.

## Endpoints utilizados

### Microservicios propios (Spring Boot)

**ms-usuarios (`http://localhost:8081`)**
- `GET /api/health` - Estado del servicio
- `POST /api/auth/login` - Inicio de sesion
- `POST /api/auth/register` - Registro de colaborador
- `POST /api/auth/recover/solicitar` - Generacion de codigo de recuperacion
- `POST /api/auth/recover` - Cambio de contrasena con codigo
- `GET /api/usuarios` - Listado de usuarios
- `PUT /api/usuarios/{id}` - Actualizacion de perfil
- `PATCH /api/usuarios/{id}/perfil` - Cambio de rol
- `DELETE /api/usuarios/{id}` - Eliminacion de usuario

**ms-catalogo (`http://localhost:8082`)**
- `GET /api/health` - Estado del servicio
- `GET /api/destinos` - Listado de clinicas y hospitales
- `POST /api/destinos` - Crear destino
- `DELETE /api/destinos/{id}` - Eliminar destino
- `GET /api/vehiculos` - Listado de vehiculos y rendimiento
- `GET /api/tarifa` - Obtener tarifa vigente de combustible
- `PUT /api/tarifa` - Actualizar tarifa

**ms-traslados (`http://localhost:8083`)**
- `GET /api/health` - Estado del servicio
- `GET /api/traslados` - Listar traslados
- `GET /api/traslados/{id}` - Detalle de traslado
- `POST /api/traslados` - Registrar traslado
- `POST /api/traslados/sync` - Sincronizacion en lote desde modo offline
- `PATCH /api/traslados/{id}/validacion` - Validar u observar traslado
- `DELETE /api/traslados/{id}` - Eliminar traslado
- `GET /api/traslados/resumen` - Consolidado de costos

### APIs externas (Retrofit)
- `GET https://mindicador.cl/api` - Valores actuales de UF, dolar observado y UTM para reportes financieros y referencia de tarifa.
- `GET https://api.open-meteo.com/v1/forecast` - Temperatura, viento y condicion climatica segun las coordenadas del destino o del GPS.

## Como ejecutar el proyecto

### 1. Backend (microservicios Spring Boot)
Desde la raiz del proyecto:

```bash
# Con base de datos H2 local
./backend/iniciar-backend.sh

# Opcional con MySQL (XAMPP activo en localhost:3306)
./backend/iniciar-backend.sh mysql
```

Documentacion Swagger local:
- http://localhost:8081/swagger-ui.html
- http://localhost:8082/swagger-ui.html
- http://localhost:8083/swagger-ui.html

Para detener los servicios:
```bash
./backend/detener-backend.sh
```

### 2. App Android
1. Abrir la carpeta `TeqRuta` en Android Studio.
2. Esperar la sincronizacion de Gradle.
3. Ejecutar en el emulador (por defecto conecta a `10.0.2.2`). Para dispositivo fisico en la misma red Wi-Fi, cambiar la IP del servidor desde el boton de configuracion en la pantalla de inicio.

### Usuarios de prueba (clave `123456`)
- `n.ruiz@teqmed.cl` (Tecnico)
- `c.soto@teqmed.cl` (Jefe Tecnico)
- `finanzas@teqmed.cl` (Finanzas)
- `admin@teqmed.cl` (Administrador)

### 3. Pruebas unitarias y cobertura
```bash
# Pruebas unitarias Android + reporte de cobertura JaCoCo
./gradlew testDebugUnitTest jacocoTestReport

# Pruebas unitarias de los microservicios
cd backend && mvn test

# Pruebas de interfaz en emulador
./gradlew connectedDebugAndroidTest
```

## APK firmado y archivo .jks

- **APK firmado:** `release/TeqRuta-v2.0-signed.apk`
- **Archivo Keystore:** `teqruta-release.jks` (en la raiz del repositorio)
- **Configuracion de firma:** `keystore.properties`, bloque `signingConfigs` en `app/build.gradle.kts` y reglas en `app/proguard-rules.pro`.

Para recompilar y verificar la firma:
```bash
./gradlew assembleRelease
apksigner verify --print-certs release/TeqRuta-v2.0-signed.apk
```

## Estructura del proyecto

```text
TeqRuta/
├── app/                         # Codigo fuente app Android (Kotlin + Compose)
│   ├── src/main/java/com/example/teqruta/
│   │   ├── data/                # Room, DataStore, Retrofit y Repository
│   │   ├── model/               # Modelos, jerarquia de roles/vehiculos, excepciones y validadores
│   │   ├── navigation/          # Rutas y grafo de navegacion
│   │   ├── ui/                  # Pantallas Material 3, tema, componentes y adaptabilidad
│   │   ├── util/                # Almacenamiento local de fotos
│   │   └── viewmodel/           # TeqRutaViewModel
│   ├── src/test/                # Pruebas unitarias
│   └── src/androidTest/         # Pruebas de UI
├── backend/                     # Microservicios Spring Boot
│   ├── ms-usuarios/
│   ├── ms-catalogo/
│   ├── ms-traslados/
│   ├── sql/init_mysql.sql
│   ├── iniciar-backend.sh
│   └── detener-backend.sh
├── release/TeqRuta-v2.0-signed.apk
├── teqruta-release.jks
└── keystore.properties
```

## Control de versiones

Repositorio: https://github.com/And1rzz/TeqRuta

El historial completo de commits de Nicolas Ruiz se encuentra en la rama `main` (`git log --stat`), registrando la carga inicial del proyecto, creacion de los microservicios, integracion con Room/DataStore y APIs externas, pantallas de autenticacion y roles, pruebas unitarias y generacion del APK firmado.
