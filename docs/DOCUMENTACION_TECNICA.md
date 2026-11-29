# Documentación Técnica — Sistema Móvil TeqRuta (TEQMED SpA)

**Asignatura:** Desarrollo de Aplicaciones Móviles (Evaluación Parcial 5 / Examen Final Transversal)  
**Institución:** Duoc UC  
**Caso de Negocio:** TEQMED SpA — Control de Traslados en Terreno (Sede Concepción, cobertura Biobío y Araucanía)  
**Versión:** 2.0.0

---

## 1. Problemática y Propósito de la Solución

**TEQMED SpA** realiza mantención preventiva y correctiva de equipamiento médico en clínicas, hospitales y centros de diálisis de las regiones del Biobío y La Araucanía. Hasta ahora, el registro de kilometraje, peajes y combustible presentaba:

- Pérdida de registros en rutas rurales sin cobertura móvil (jornadas de 8+ horas en terreno).
- Falta de trazabilidad entre kilometraje declarado y distancia oficial de cada centro médico.
- Cálculos manuales de reembolso de combustible sujetos a discrepancias de tarifa.
- Ausencia de flujo formal de auditoría por parte de Jefatura Técnica y consolidados financieros para Gerencia.

**TeqRuta** resuelve esta problemática mediante una app móvil Android **Offline-First** conectada a un backend de **3 microservicios Spring Boot** y **2 APIs externas públicas**.

---

## 2. Arquitectura Técnica

### 2.1 Aplicación Android (`app/`)
- **Lenguaje y UI:** Kotlin 2.2.10 + Jetpack Compose + Material 3 (soporte modo claro/oscuro).
- **Patrón de arquitectura:** **MVVM + Repository** con inyección de dependencias por constructor (`TeqRutaViewModel(repository)` + `TeqRutaViewModel.factory(context)`), lo que desacopla la lógica de presentación de Android y habilita pruebas unitarias en JVM.
- **Gestión de estado:** `StateFlow` / `MutableStateFlow` recolectados con `collectAsStateWithLifecycle()`, más `SharedFlow` para eventos efímeros (`SnackbarHostState`).
- **Navegación:** `Navigation Compose` con rutas tipadas (`sealed class Screen`), `NavigationBar` inferior con `BadgedBox` para alertas pendientes y paso de argumento tipado (`trasladoId: Long`) hacia `DetalleTrasladoScreen`.

### 2.2 Persistencia Local Híbrida
1. **Room (SQLite — `teqruta_local.db`):**
   - `traslados`: almacena traslados con estado de sincronización (`sincronizado`, `remoteId`), GPS, ruta de foto, cálculos auditables y estado de validación.
   - `destinos`: catastro persistente de clínicas y hospitales (con coordenadas geográficas `latitud`/`longitud`).
   - `vehiculos`: flota empresarial y particular con rendimiento (`km/L`).
2. **DataStore Preferences (`preferencias_teqruta_v2`):**
   - Estado de conectividad (`modo_online`), tarifa centralizada vigente, fuente de la tarifa, IP/Host del backend, sesión del colaborador y caché offline de indicadores económicos.
3. **Almacenamiento Interno de Evidencia (`PhotoStorage`):**
   - Las fotografías tomadas con cámara (`FileProvider`) o seleccionadas desde galería se copian a `filesDir/comprobantes/`, evitando su eliminación al limpiar la caché del sistema.

### 2.3 Consumo de APIs Externas Públicas (Retrofit + OkHttp)
1. **Indicadores Económicos de Chile — `https://mindicador.cl/api`** (`MindicadorApiService`):
   - Obtiene en vivo **UF**, **Dólar observado (USD)** y **UTM**.
   - Se utiliza en `ResumenCostosScreen` para expresar el gasto operativo total en CLP, UF y USD, y en `TarifasDestinosScreen` para indexar de manera trazable la tarifa referencial de combustible.
   - Incluye caché automática en DataStore en caso de operar sin acceso a internet.
2. **Clima en Terreno — `https://api.open-meteo.com/v1/forecast`** (`OpenMeteoApiService`):
   - Consulta temperatura (°C), velocidad del viento (km/h) y código meteorológico WMO para las coordenadas del centro médico seleccionado o la ubicación GPS capturada en terreno.

### 2.4 Ecosistema de Microservicios Spring Boot (`backend/`)
Construido en **Java 21 + Spring Boot 3.4.3 + Spring Data JPA + Jakarta Validation + SpringDoc OpenAPI (Swagger UI)** con soporte dual de base de datos (**H2 persistente** por defecto y perfil **`mysql`** para XAMPP):

| Microservicio | Puerto | Responsabilidad | Base de Datos |
| :--- | :-: | :--- | :--- |
| **`ms-usuarios`** | `8081` | Autenticación con hash SHA-256, registro de colaboradores y gestión de perfiles (`Técnico`, `Jefe Técnico`, `Admin / Finanzas`). | `teqruta_usuarios_db` |
| **`ms-catalogo`** | `8082` | CRUD de destinos (clínicas/hospitales), consulta de vehículos y administración de tarifa centralizada de combustible. | `teqruta_catalogo_db` |
| **`ms-traslados`** | `8083` | Registro de traslados con recálculo auditable en servidor, sincronización batch idempotente desde modo offline, auditoría de Jefatura y reportes agregados. | `teqruta_traslados_db` |

---

## 3. Catálogo de Endpoints REST

### `ms-usuarios` (`http://localhost:8081`)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/health` | Verifica estado operativo del servicio (`UP`). |
| `POST` | `/api/auth/login` | Autentica colaborador existente (valida hash de clave) o registra nuevo colaborador. Devuelve token y perfil. |
| `GET` | `/api/usuarios` | Lista colaboradores registrados (sin exponer contraseñas). |
| `PATCH` | `/api/usuarios/{id}/perfil` | Actualiza el rol activo del colaborador. |

### `ms-catalogo` (`http://localhost:8082`)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/health` | Verifica estado operativo del servicio. |
| `GET` | `/api/destinos` | Lista el catastro vigente de clínicas y hospitales. |
| `POST` | `/api/destinos` | Crea un nuevo destino validado (`@Valid`). |
| `DELETE` | `/api/destinos/{id}` | Elimina un destino (impide borrar si solo queda 1). |
| `GET` | `/api/vehiculos` | Lista vehículos disponibles y sus rendimientos (`km/L`). |
| `GET` | `/api/tarifa` | Obtiene la tarifa vigente de combustible. |
| `PUT` | `/api/tarifa` | Actualiza la tarifa centralizada (rango `$500`–`$3.000`). |

### `ms-traslados` (`http://localhost:8083`)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/health` | Verifica estado operativo del servicio. |
| `GET` | `/api/traslados` | Lista todos los traslados ordenados del más reciente al más antiguo. |
| `GET` | `/api/traslados/{id}` | Obtiene el detalle de un traslado específico. |
| `POST` | `/api/traslados` | Registra un traslado recalculando combustible, total y desviación en servidor. |
| `POST` | `/api/traslados/sync` | Sincronización en lote desde modo offline (idempotente por `clienteLocalId` para evitar duplicados). |
| `PATCH` | `/api/traslados/{id}/validacion` | Actualiza estado (`Validado` / `Observado` / `Pendiente`) y observación de Jefatura. |
| `DELETE` | `/api/traslados/{id}` | Elimina un traslado. |
| `GET` | `/api/traslados/resumen` | Devuelve consolidado de costos por cliente, técnico y vehículo. |

---

## 4. Reglas de Negocio y Validaciones

1. **Cálculo de Combustible:**
   $$\text{Costo Combustible} = \text{round}\left(\frac{\text{kmDeclarados}}{\text{rendimientoKmLitro}} \times \text{tarifaPorLitro}\right)$$
2. **Costo Total Auditable:**
   $$\text{Costo Total} = \text{Costo Combustible} + \text{Peaje}$$
3. **Detección de Desviaciones:**
   Si $\text{kmDeclarados} > \text{round}(\text{kmOficiales} \times 1.20)$, el traslado se marca automáticamente con `tieneDesviacion = true` para revisión prioritaria de Jefatura Técnica.
4. **Validación de Formularios (`Validadores.kt`):**
   - Login: nombre mínimo 3 caracteres, correo con regex válida, contraseña mínimo 6 caracteres y consentimiento expreso Ley 19.628.
   - Traslado: formato horario `HH:mm`, `horaFin > horaInicio`, `1 <= km <= 3000`, `0 <= peaje <= 200000`.
   - Catálogo y Tarifas: tarifa entre `$500` y `$3.000`, nombre y ciudad mínimo 3 caracteres.

---

## 5. Estrategia de Pruebas Unitarias y de UI (Testing Híbrido — Guía 15 DSY1105)

### Android Unit Tests (`app/src/test/java/com/example/teqruta/`) — JUnit 5 + Kotest + MockK
Configurado con `useJUnitPlatform()` en `app/build.gradle.kts`:
- `ExampleUnitTest` (**JUnit 5**): cálculos de combustible (casos normales y bordes), detección exacta del umbral de 20% de desviación, porcentaje de exceso y serialización offline.
- `ValidadoresTest` (**JUnit 5**): pruebas de regex de correo, orden cronológico de horarios, validación completa de formularios de login, traslado, destinos, tarifa y traducción de códigos meteorológicos WMO.
- `TeqRutaRepositoryTest` (**Kotest `StringSpec` + MockK**): pruebas de `TeqRutaRepositoryImpl` mockeando `MindicadorApiService`, `OpenMeteoApiService`, DAOs de Room y DataStore (consumo en vivo, fallback a caché y persistencia offline).
- `TeqRutaViewModelTest` (**Kotest `StringSpec` + MockK + `kotlinx-coroutines-test`**): carga inicial, autenticación, registro con detección de desviación, sincronización batch e indexación de tarifa con API externa.

### Android Compose UI Tests (`app/src/androidTest/java/com/example/teqruta/`)
- `TeqRutaUiTest` (**Compose UI Test** con `createAndroidComposeRule<ComponentActivity>()`): valida renderizado y errores de validación en `LoginScreen`, y despliegue del consolidado financiero en `ResumenCostosScreen`.

### Microservicios Spring Boot (`backend/*/src/test/`)
- `UsuarioServiceTest` (`ms-usuarios`): login exitoso con actualización de perfil y rechazo HTTP `401 Unauthorized` ante contraseña incorrecta.
- `CatalogoServiceTest` (`ms-catalogo`): protección contra eliminación del último destino (`400 Bad Request`) y actualización de tarifa.
- `TrasladoServiceTest` (`ms-traslados`): cálculo centralizado de costos, detección de desviación y rechazo de estado de validación inválido.

---

## 6. Generación y Verificación de APK Firmado

- **Keystore:** par de claves RSA 2048 bits (`teqruta-release.jks`, alias `teqruta_release`).
- **Seguridad de credenciales:** las contraseñas se leen desde `keystore.properties` (ignorado en `.gitignore`); en el repositorio solo se versiona `keystore.properties.example`.
- **Optimización y Ofuscación:** R8 habilitado en `release` (`isMinifyEnabled = true`, `isShrinkResources = true`) con reglas específicas en `app/proguard-rules.pro` para conservar DTOs de Retrofit/Gson y entidades Room.
- **Verificación:** validado criptográficamente mediante `apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk`.
