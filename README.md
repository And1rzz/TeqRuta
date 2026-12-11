# TeqRuta · TEQMED SpA — Evaluación Final Transversal (EFT · DSY1105)

## 1. Nombre de la Aplicación
**TeqRuta (TEQMED SpA)** — Aplicación móvil Android nativa (**Kotlin + Jetpack Compose + Material 3**) con arquitectura **MVVM + Repository (Offline-First)**, persistencia híbrida (**Room SQLite + DataStore Preferences**), consumo de **2 APIs externas públicas** y conexión en tiempo real con **3 microservicios Spring Boot**.

## 2. Integrante del Proyecto
- **Nicolás Ruiz** (`andresruizqn@gmail.com`) — Desarrollo integral (Frontend Android, Microservicios Spring Boot, Pruebas Unitarias/UI, Firma Release y Documentación). *(Modalidad individual).*

---

## 3. Funcionalidades Principales y Cumplimiento de la Pauta EFT

### A. Caso de Negocio Real (TEQMED SpA — Biobío y La Araucanía)
Resuelve el control auditable de traslados en terreno hacia clínicas, hospitales y centros de diálisis (donde suele perderse la señal móvil), calculando de forma centralizada combustible y peajes, detectando automáticamente desviaciones de kilometraje mayores al **20%** y respaldando cada viaje con **GPS real** y **fotografía persistente**.

### B. 4 Roles de Usuario con Privilegios Diferenciados (POO Polimórfica — `RolTeqmed.kt`)
| Rol (`RolTeqmed`) | Registrar Traslados | Historial | Validar / Eliminar | Reporte Costos (CLP/UF/USD) | Tarifas / Catastro | Gestión Usuarios |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **1. Técnico** | ✅ | ✅ (consulta) | ❌ | ❌ | ❌ | ❌ |
| **2. Jefe Técnico** | ✅ | ✅ (auditoría) | ✅ | ✅ | ❌ | ❌ |
| **3. Finanzas** | ❌ | ✅ (contable) | ❌ | ✅ | ❌ | ❌ |
| **4. Administrador** | ✅ | ✅ (total) | ✅ | ✅ | ✅ | ✅ |

### C. Flujos Obligatorios de Cuenta y Pantallas (10 Pantallas Material 3)
1. **Inicio de sesión** (`LoginScreen.kt`) con validación por campo, íconos de error, selector de 4 roles y autocompletado demo por rol.
2. **Registro de usuarios** (`RegistroScreen.kt` → `POST /api/auth/register`) con selección de rol, validación de contraseña/confirmación, teléfono y Ley 19.628.
3. **Recuperación de contraseña** (`RecuperarClaveScreen.kt` → `POST /api/auth/recover/solicitar` y `POST /api/auth/recover`) en 2 pasos con código de verificación de 6 dígitos.
4. **Modificación de perfil** (`PerfilScreen.kt` → `PUT /api/usuarios/{id}` + DataStore) con edición de datos, cambio opcional de clave, **foto de perfil con Cámara/Galería nativa (`ImagenInteligente`)** y panel exclusivo de **Administrador** para gestionar roles de colaboradores.
5. **Panel Principal adaptativo** (`MenuPrincipalScreen.kt` — `WindowSizeClass`: `Compact`, `Medium`, `Expanded`, `NavigationBar` ↔ `NavigationRail`, `ModalNavigationDrawer`, estado en vivo de los 3 microservicios y APIs externas).
6. **Registro de traslados en terreno** (`RegistrarTrasladoScreen.kt`) con validación horaria/numérica, **GPS real**, **Cámara/Galería con `FileProvider`**, clima Open-Meteo, política polimórfica de vehículo y detección animada de desviación >20%.
7. **Historial y auditoría** (`HistorialTrasladosScreen.kt`) con búsqueda y filtros (`rememberSaveable`), sincronización batch offline y badges de estado.
8. **Detalle auditable con parámetro tipado** (`DetalleTrasladoScreen.kt` — `trasladoId: Long`) con validación de Jefatura, desglose de costos y foto adjunta.
9. **Reporte financiero de costos** (`ResumenCostosScreen.kt`) con consolidado en **CLP, UF y USD** (`mindicador.cl`) por cliente, técnico y vehículo.
10. **Tarifas, servidor y catastro de clínicas** (`TarifasDestinosScreen.kt`) exclusivo de **Administrador**, con indexación de tarifa desde `mindicador.cl` y CRUD de destinos en Room + `ms-catalogo`.

### D. Programación Orientada a Objetos (IE 1.3.1) y Excepciones Específicas
- **Clases, Herencia y Polimorfismo:**
  - `model/VehiculoFlota.kt`: clase abstracta `VehiculoFlota` heredada por `VehiculoEmpresa` y `VehiculoParticular`, con métodos polimórficos `calcularBonificacionDesgaste()`, `calcularCostoOperativoTotal()` y `descripcionPolitica()`.
  - `model/RolTeqmed.kt`: jerarquía sellada de los 4 roles (`Tecnico`, `JefeTecnico`, `Finanzas`, `Administrador`) que sobreescriben polimórficamente sus permisos.
- **Excepciones Específicas (`try-catch`):** `model/TeqRutaException.kt` (`CredencialesInvalidasException`, `UsuarioDuplicadoException`, `UsuarioNoEncontradoException`, `ReglaNegocioException`, `ServicioNoDisponibleException`) combinadas con captura explícita de `HttpException`, `SocketTimeoutException`, `ConnectException` e `IOException` en `TeqRutaRepositoryImpl`.

### E. Recursos Nativos Integrados (2+ Recursos)
1. **Geolocalización GPS (`play-services-location`)** con solicitud de permisos `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` e integración directa con la API de clima Open-Meteo.
2. **Cámara y Galería + Almacenamiento Interno (`FileProvider`, `PickVisualMedia`, `PhotoStorage`, `ImagenInteligente`)** con solicitud segura de permiso `CAMERA` y persistencia en `filesDir/comprobantes/`.

---

## 4. Endpoints Utilizados (Microservicios Propios y APIs Externas)

### Microservicios Propios Spring Boot 3.4 + Java 21 + JPA + Swagger (`backend/`)
| Microservicio | Puerto | Método | Endpoint | Función |
| :--- | :-: | :---: | :--- | :--- |
| **`ms-usuarios`** | `8081` | `GET` | `/api/health` | Estado de salud del microservicio |
| **`ms-usuarios`** | `8081` | `POST` | `/api/auth/login` | Autenticación con hash SHA-256 |
| **`ms-usuarios`** | `8081` | `POST` | `/api/auth/register` | Registro de nuevo colaborador (`201` / `409`) |
| **`ms-usuarios`** | `8081` | `POST` | `/api/auth/recover/solicitar` | Genera código de verificación de 6 dígitos (`404` si no existe) |
| **`ms-usuarios`** | `8081` | `POST` | `/api/auth/recover` | Valida código y restablece contraseña |
| **`ms-usuarios`** | `8081` | `GET` | `/api/usuarios` | Lista colaboradores registrados |
| **`ms-usuarios`** | `8081` | `PUT` | `/api/usuarios/{id}` | Modifica perfil (nombre, teléfono, cargo, foto, clave) |
| **`ms-usuarios`** | `8081` | `PATCH` | `/api/usuarios/{id}/perfil` | Cambia rol operativo entre los 4 roles |
| **`ms-usuarios`** | `8081` | `DELETE` | `/api/usuarios/{id}` | Elimina colaborador |
| **`ms-catalogo`** | `8082` | `GET` | `/api/health` | Estado de salud |
| **`ms-catalogo`** | `8082` | `GET/POST/DELETE` | `/api/destinos`, `/api/destinos/{id}` | CRUD catastro de clínicas y hospitales |
| **`ms-catalogo`** | `8082` | `GET` | `/api/vehiculos` | Flota de vehículos y rendimientos (`km/L`) |
| **`ms-catalogo`** | `8082` | `GET/PUT` | `/api/tarifa` | Consulta y actualización de tarifa centralizada |
| **`ms-traslados`** | `8083` | `GET` | `/api/health` | Estado de salud |
| **`ms-traslados`** | `8083` | `GET/POST` | `/api/traslados` | Listar y registrar traslados auditables |
| **`ms-traslados`** | `8083` | `POST` | `/api/traslados/sync` | Sincronización batch idempotente desde modo offline |
| **`ms-traslados`** | `8083` | `PATCH` | `/api/traslados/{id}/validacion` | Validación u observación de Jefatura |
| **`ms-traslados`** | `8083` | `DELETE` | `/api/traslados/{id}` | Eliminación de traslado |
| **`ms-traslados`** | `8083` | `GET` | `/api/traslados/resumen` | Consolidado financiero agregado |

### APIs Externas Públicas (consumidas vía Retrofit 2.11 + Gson)
1. **Indicadores Económicos Chile:** `GET https://mindicador.cl/api` (`UF`, `Dólar observado`, `UTM`) — integrada en Inicio, Reporte de Costos y Tarifas (con caché en DataStore).
2. **Clima en Terreno:** `GET https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,wind_speed_10m,weather_code&timezone=auto` — integrada en Inicio y Registrar Traslado.

---

## 5. Instrucciones para Ejecutar el Proyecto

### Paso 1: Levantar los 3 Microservicios Spring Boot
Desde la raíz del repositorio en Terminal:
```bash
# Opción recomendada (H2 persistente local, listo al instante):
./backend/iniciar-backend.sh

# Opción alternativa con MySQL (XAMPP activo en puerto 3306):
./backend/iniciar-backend.sh mysql
```
Swagger UI disponibles en el navegador:
- `http://localhost:8081/swagger-ui.html` (`ms-usuarios`)
- `http://localhost:8082/swagger-ui.html` (`ms-catalogo`)
- `http://localhost:8083/swagger-ui.html` (`ms-traslados`)

Para detener el backend: `./backend/detener-backend.sh`

### Paso 2: Ejecutar la App Móvil en Android Studio
1. Abre **Android Studio** → **Open** → selecciona la carpeta `TeqRuta`.
2. Espera la sincronización de Gradle y ejecuta en el emulador **`medium_phone`** (API 36) o celular físico.
3. En el Emulador, el host por defecto es `10.0.2.2` (apunta al `localhost` del equipo). En celular físico en el mismo Wi-Fi, cambia la IP desde el ícono de servidor en la esquina superior derecha de **Inicio**.

### Cuentas Demo Precargadas (Contraseña universal: `123456`)
| Rol | Nombre | Correo |
| :--- | :--- | :--- |
| **Técnico** | Nicolás Ruiz | `n.ruiz@teqmed.cl` |
| **Jefe Técnico** | Camila Soto | `c.soto@teqmed.cl` |
| **Finanzas** | Rodrigo Paredes | `finanzas@teqmed.cl` |
| **Administrador** | Dirección TEQMED | `admin@teqmed.cl` |

### Paso 3: Ejecutar Pruebas Unitarias y Verificar Cobertura JaCoCo (≥ 80%)
```bash
# 34 pruebas unitarias Android (Kotest + JUnit 5 + MockK) + reporte JaCoCo
./gradlew testDebugUnitTest jacocoTestReport

# Reporte HTML de cobertura lógica (92.2% líneas / 90.8% instrucciones):
# app/build/reports/jacoco/jacocoTestReport/html/index.html

# 13 pruebas unitarias de los 3 microservicios Spring Boot (JUnit 5 + Mockito)
(cd backend && mvn test)

# Pruebas instrumentadas Compose UI Test (con emulador encendido)
./gradlew connectedDebugAndroidTest
```

---

## 6. APK Firmado y Ubicación del Archivo `.jks` (IE 3.3.1)
Para cumplir con la pauta de entrega de la Evaluación Final Transversal, el repositorio incluye los archivos funcionales de firma y distribución:

- **APK Firmado (Release R8/ProGuard):** [`release/TeqRuta-v2.0-signed.apk`](release/TeqRuta-v2.0-signed.apk) *(2.0 MB, también generado en `app/build/outputs/apk/release/app-release.apk`)*.
- **Keystore (`.jks`):** [`teqruta-release.jks`](teqruta-release.jks) *(RSA 2048 bits, alias `teqruta_release`)*.
- **Configuración de firma:** [`keystore.properties`](keystore.properties) (plantilla en [`keystore.properties.example`](keystore.properties.example)), bloque `signingConfigs` en [`app/build.gradle.kts`](app/build.gradle.kts) y reglas R8 en [`app/proguard-rules.pro`](app/proguard-rules.pro).

> *Nota técnica:* En entornos productivos reales el `.jks` y `keystore.properties` se excluyen del repositorio y se gestionan mediante secretos CI/CD; aquí se versionan únicamente porque la pauta académica EFT exige entregarlos junto al proyecto.

Comandos para regenerar y verificar criptográficamente el APK:
```bash
./gradlew assembleRelease
apksigner verify --print-certs release/TeqRuta-v2.0-signed.apk
```

---

## 7. Estructura del Código Fuente (App Móvil y Microservicios)
```text
TeqRuta/
├── app/                                # App Android (Kotlin · Compose · Material 3 · Room · Retrofit)
│   ├── src/main/java/com/example/teqruta/
│   │   ├── data/local/                 # Room Database, DAOs y Entities
│   │   ├── data/remote/                # Retrofit APIs (Spring Boot + mindicador.cl + Open-Meteo)
│   │   ├── data/repository/            # TeqRutaRepository (Offline-First + try-catch específico)
│   │   ├── model/                      # POO (VehiculoFlota, RolTeqmed), Excepciones y Validadores
│   │   ├── navigation/                 # Screen, NavigationEvent y AppNavigation (4 roles)
│   │   ├── ui/components/              # ImagenInteligente (Cámara/Galería)
│   │   ├── ui/screen/                  # 10 pantallas Material 3 (incl. Registro, Recuperar y Perfil)
│   │   ├── ui/theme/                   # Paleta corporativa TEQMED Light/Dark
│   │   ├── ui/utils/                   # WindowSizeUtils (Compact / Medium / Expanded)
│   │   ├── util/                       # PhotoStorage (FileProvider + almacenamiento interno)
│   │   └── viewmodel/                  # TeqRutaViewModel (StateFlow / SharedFlow)
│   ├── src/test/                       # 34 pruebas unitarias (JUnit 5 + Kotest + MockK) — 92.2% JaCoCo
│   └── src/androidTest/                # Pruebas instrumentadas Compose UI Test
├── backend/                            # 3 Microservicios Spring Boot (Maven multi-módulo)
│   ├── ms-usuarios/                    # :8081 Auth, 4 roles, registro, recuperación y perfil
│   ├── ms-catalogo/                    # :8082 Destinos, vehículos y tarifa centralizada
│   ├── ms-traslados/                   # :8083 CRUD, sync batch offline, auditoría y resumen
│   ├── sql/init_mysql.sql              # Script SQL opcional para MySQL / XAMPP
│   ├── iniciar-backend.sh              # Inicia los 3 servicios en un comando
│   └── detener-backend.sh              # Detiene los 3 servicios
├── docs/
│   ├── DOCUMENTACION_TECNICA.md        # Arquitectura, modelo de datos, POO, pruebas y release
│   └── GUIA_DEFENSA_15_MIN.md          # Guión de defensa individual (80% EFT) y cambios en vivo
├── release/TeqRuta-v2.0-signed.apk     # APK firmado listo para instalar en dispositivos reales
├── teqruta-release.jks                 # Keystore de firma digital (RSA 2048)
└── keystore.properties                 # Configuración de firma para Gradle
```

---

## 8. Evidencia de Desarrollo y Control de Versiones
- **Repositorio público en GitHub:** https://github.com/And1rzz/TeqRuta

El desarrollo progresivo quedó registrado en commits atómicos y verificables en la rama `main`:
- `8a53b22` — Estado inicial del proyecto TeqRuta (base EP4).
- `36ab6bb` — Implementación de los 3 microservicios Spring Boot (`ms-usuarios`, `ms-catalogo`, `ms-traslados`) con JPA, Swagger y tests JUnit 5.
- `d91bf4a` — Arquitectura MVVM + Room + DataStore + Retrofit, Material 3, APIs externas, sincronización Spring Boot, tests unitarios y firma Release.
- `c2ea55c` — Optimización de timeouts de red para APIs externas.
- `8693037` / `902fb91` — Alineación integral a Guías 7–15 DSY1105 (`WindowSizeClass` 3 tamaños, `NavigationEvent`, `ModalNavigationDrawer`, `ImagenInteligente`, Kotest + MockK + Compose UI Tests).
- `923489a` — Microservicio `ms-usuarios`: 4 roles, registro (`201`/`409`), recuperación de contraseña en 2 pasos y modificación de perfil (`PUT`/`PATCH`/`DELETE`).
- `5118748` — App Android: POO (`VehiculoFlota` y `RolTeqmed`), excepciones específicas (`TeqRutaException`), 4 roles diferenciados y pantallas de Registro, Recuperación y Perfil.
- `dc8b334` — Cobertura JaCoCo (**92.2%**), 34 pruebas unitarias Android, APK firmado verificado (`release/TeqRuta-v2.0-signed.apk`) y documentación EFT.

Consultar historial completo con: `git log --stat`
