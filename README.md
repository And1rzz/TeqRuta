# TeqRuta · TEQMED SpA (Examen Final Transversal / EP5)

Aplicación móvil Android nativa (**Kotlin + Jetpack Compose + Material 3**) integrada con un ecosistema de **3 microservicios Spring Boot**, persistencia local **Room + DataStore (Offline-First)** y consumo en tiempo real de **APIs externas públicas** (`mindicador.cl` y `Open-Meteo`), diseñada para el control auditable de traslados en terreno del equipo técnico de **TEQMED SpA** (Regiones del Biobío y La Araucanía).

---

## Cumplimiento de los 10 Criterios de Evaluación (EP5 / EFT)

| # | Criterio | Implementación en TeqRuta (Alineada a Guías 7–15 DSY1105) |
| :-: | :--- | :--- |
| 1 | **Diseño visual Material 3 + Adaptabilidad** | Tema corporativo claro/oscuro (`ui/theme`), logo vectorial `res/drawable/logo_teqmed.xml` (Guía 8), **`WindowSizeUtils.kt`** con `WindowSizeClass` (Guía 9: `NavigationBar` en `Compact` y `NavigationRail` + 2 columnas en `Medium`/`Expanded`), `ModalNavigationDrawer`, `TopAppBar`, `SnackbarHost` y `@Preview`. |
| 2 | **Formularios validados** | Validaciones centralizadas en `model/Validadores.kt` (Guía 11): regex de email, visibilidad de contraseña, validación cronológica `HH:mm` (`horaFin > horaInicio`), rangos de kilometraje/peaje/tarifa y errores por campo al registrar destinos. |
| 3 | **Navegación fluida** | `Screen` (`sealed class`), **`NavigationEvent`** (`SharedFlow` en `ViewModel`, Guía 10), `ModalNavigationDrawer` + `NavigationBar`/`NavigationRail` adaptativa y paso de argumentos a `DetalleTrasladoScreen(trasladoId)`. |
| 4 | **Gestión de estado y recursos nativos** | Arquitectura **MVVM + Repository**, `StateFlow`, `derivedStateOf` + `animateColorAsState` + `AnimatedVisibility` (Guía 12), GPS real y componente reutilizable **`ui/components/ImagenInteligente.kt`** con Cámara/Galería + `FileProvider` (Guía 13). |
| 5 | **Almacenamiento local** | **Room (SQLite)** para `traslados`, `destinos` y `vehiculos` + **DataStore Preferences** para sesión, tarifa, host backend, modo offline y caché de indicadores + fotos persistentes en `filesDir/comprobantes/`. |
| 6 | **Consumo de APIs externas** | Consumo real vía **Retrofit 2.11 + Gson + Corrutinas** (Guía 14) de **`https://mindicador.cl/api`** (UF, Dólar observado y UTM en vivo) y **`https://api.open-meteo.com/v1/forecast`** (clima en tiempo real del destino o GPS). |
| 7 | **Conexión con microservicios Spring Boot** | 3 microservicios REST en `backend/`: **`ms-usuarios` (:8081)**, **`ms-catalogo` (:8082)** y **`ms-traslados` (:8083)** con JPA, validación, Swagger UI, soporte **H2 y MySQL (XAMPP)** y sincronización offline en lote (`POST /api/traslados/sync`). |
| 8 | **Pruebas unitarias y de UI (Testing Híbrido)** | **Kotest (`StringSpec`) + JUnit 5 (`useJUnitPlatform()`) + MockK (`mockk`/`coEvery`) + `kotlinx-coroutines-test`** en `src/test/` + **Compose UI Tests** (`createAndroidComposeRule`) en `src/androidTest/` (Guía 15) + tests JUnit 5/Mockito en Spring Boot. |
| 9 | **Generación de APK firmado** | Firma digital `release` configurada mediante `keystore.properties` (excluido de Git), R8/ProGuard en `app/proguard-rules.pro` y APK firmado verificado con `apksigner`. |
| 10 | **Documentación técnica** | Este `README.md`, la documentación técnica detallada en `docs/DOCUMENTACION_TECNICA.md` y la guía de defensa individual en `docs/GUIA_DEFENSA_15_MIN.md`. |

---

## Arquitectura del Sistema

```mermaid
flowchart LR
    subgraph Android["App Android TeqRuta (Kotlin · Compose · Material 3)"]
        UI["7 Pantallas M3 + NavHost"]
        VM["TeqRutaViewModel (StateFlow)"]
        REPO["TeqRutaRepositoryImpl (Offline-First)"]
        ROOM["Room SQLite (Traslados, Destinos, Vehículos)"]
        DS["DataStore (Sesión, Tarifa, Host, Caché)"]
        UI --> VM --> REPO
        REPO --> ROOM
        REPO --> DS
    end

    subgraph Backend["Microservicios Spring Boot 3.4 + Java 21"]
        MS1["ms-usuarios :8081"]
        MS2["ms-catalogo :8082"]
        MS3["ms-traslados :8083"]
        DB["H2 Persistente / MySQL (XAMPP)"]
        MS1 --> DB
        MS2 --> DB
        MS3 --> DB
    end

    subgraph External["APIs Externas Públicas"]
        EXT1["mindicador.cl (UF / USD / UTM)"]
        EXT2["Open-Meteo (Clima en Terreno)"]
    end

    REPO -- Retrofit REST --> MS1
    REPO -- Retrofit REST --> MS2
    REPO -- Retrofit REST --> MS3
    REPO -- Retrofit HTTPS --> EXT1
    REPO -- Retrofit HTTPS --> EXT2
```

---

## Estructura del Repositorio

```text
TeqRuta/
├── app/                          # Módulo Android (Jetpack Compose + Material 3 + Room + Retrofit)
│   ├── src/main/java/com/example/teqruta/
│   │   ├── data/local/           # Room Database, DAOs y Entities
│   │   ├── data/remote/          # Retrofit APIs (Spring Boot + mindicador.cl + Open-Meteo)
│   │   ├── data/repository/      # TeqRutaRepository (estrategia Offline-First)
│   │   ├── model/                # Modelos de dominio, estados UI y Validadores
│   │   ├── navigation/           # AppNavigation (rutas tipadas + NavigationBar + SnackbarHost)
│   │   ├── ui/screen/            # 7 pantallas Material 3
│   │   ├── ui/theme/             # Paleta TEQMED Light/Dark y Tipografía
│   │   ├── util/                 # PhotoStorage (persistencia de comprobantes)
│   │   └── viewmodel/            # TeqRutaViewModel + Factory
│   └── src/test/                 # Pruebas unitarias Android (JUnit + Coroutines Test)
├── backend/                      # Ecosistema Spring Boot (Maven multi-módulo)
│   ├── ms-usuarios/              # Puerto 8081 · Auth, perfiles y colaboradores
│   ├── ms-catalogo/              # Puerto 8082 · Destinos, vehículos y tarifa centralizada
│   ├── ms-traslados/             # Puerto 8083 · CRUD, sync batch offline, validación y resumen
│   ├── sql/init_mysql.sql        # Script opcional para MySQL / XAMPP
│   ├── iniciar-backend.sh        # Levanta los 3 microservicios en un comando
│   └── detener-backend.sh        # Detiene los 3 microservicios
├── docs/
│   ├── DOCUMENTACION_TECNICA.md  # Informe técnico completo del proyecto
│   └── GUIA_DEFENSA_15_MIN.md    # Guión de defensa individual paso a paso
└── keystore.properties.example   # Plantilla segura para firma Release
```

---

## Cómo Ejecutar el Proyecto

### 1. Levantar los Microservicios Spring Boot

Desde la raíz del proyecto en Terminal:

```bash
# Opción A (Recomendada para demo rápida): base de datos H2 persistente local
./backend/iniciar-backend.sh

# Opción B: usando MySQL de XAMPP (iniciar MySQL primero en XAMPP)
./backend/iniciar-backend.sh mysql
```

Swagger UI disponibles en el navegador:
- `http://localhost:8081/swagger-ui.html` (`ms-usuarios`)
- `http://localhost:8082/swagger-ui.html` (`ms-catalogo`)
- `http://localhost:8083/swagger-ui.html` (`ms-traslados`)

Para detenerlos:
```bash
./backend/detener-backend.sh
```

### 2. Abrir y Ejecutar en Android Studio

1. Abre **Android Studio** -> **Open** -> selecciona la carpeta `TeqRuta`.
2. Espera a que termine la sincronización de Gradle.
3. Selecciona el emulador **`medium_phone`** (API 36) y presiona **Run (▶)**.
4. En el Emulador, la app apunta automáticamente a `10.0.2.2` (que redirige al `localhost` de tu computador).  
   Si pruebas en un **celular físico** en la misma red Wi-Fi, toca el ícono de servidor en la esquina superior derecha de **Inicio** (o entra a **Tarifas**) e ingresa la IP local de tu Mac/PC.

### Credenciales Demo Precargadas
- **Correo:** `n.ruiz@teqmed.cl` (Técnico) | `c.soto@teqmed.cl` (Jefe Técnico) | `admin@teqmed.cl` (Admin / Finanzas)
- **Contraseña:** `123456`
- También puedes usar el botón **"Autocompletar credenciales demo"** en el Login.

---

## Pruebas Unitarias

```bash
# Pruebas unitarias Android (JUnit 4 + Coroutines Test)
./gradlew testDebugUnitTest

# Pruebas unitarias de los 3 microservicios Spring Boot (JUnit 5 + Mockito)
(cd backend && mvn test)
```

---

## Generación de APK Firmado (Release)

1. Copia `keystore.properties.example` a `keystore.properties` (este archivo está ignorado por Git para proteger contraseñas) y apunta a tu keystore `.jks`.
2. Ejecuta:
   ```bash
   ./gradlew assembleRelease
   ```
3. El APK firmado queda en:
   `app/build/outputs/apk/release/app-release.apk`
4. Verificación de firma digital:
   ```bash
   apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
   ```
