# Documentación Técnica — Sistema Móvil TeqRuta (TEQMED SpA · EFT DSY1105)

**Asignatura:** Desarrollo de Aplicaciones Móviles (Evaluación Final Transversal — EFT)  
**Institución:** Duoc UC  
**Integrante:** Nicolás Ruiz  
**Caso de Negocio:** TEQMED SpA — Control de Traslados en Terreno (Sede Concepción, cobertura Biobío y La Araucanía)  
**Versión:** 2.0.0

---

## 1. Problemática y Propósito de la Solución

**TEQMED SpA** realiza mantención preventiva y correctiva de equipamiento médico en clínicas, hospitales y centros de diálisis del Biobío y La Araucanía. TeqRuta soluciona la pérdida de registros en zonas sin cobertura móvil, la falta de control sobre desviaciones de kilometraje (>20%), el cálculo manual de combustible y la ausencia de trazabilidad por roles mediante una arquitectura **Offline-First** (Android + Room/DataStore + 3 Microservicios Spring Boot + 2 APIs Externas).

---

## 2. Arquitectura Técnica y Programación Orientada a Objetos (IE 1.3.1)

### 2.1 Patrón MVVM + Repository (App Android `app/`)
- **UI (`ui/screen/`, `ui/components/`):** 10 pantallas Jetpack Compose con Material 3, soporte Light/Dark, adaptabilidad `WindowSizeClass` (`Compact`, `Medium`, `Expanded`), `ModalNavigationDrawer`, `NavigationBar`/`NavigationRail` y animaciones (`AnimatedVisibility`, `animateColorAsState`, transiciones de `NavHost`).
- **ViewModel (`viewmodel/TeqRutaViewModel.kt`):** Expone `StateFlow` inmutables hacia la UI y `SharedFlow` para eventos efímeros (`eventosSnackbar`, `navigationEvents`), recibiendo la interfaz `TeqRutaRepository` por constructor para pruebas unitarias aisladas.
- **Repository (`data/repository/TeqRutaRepository.kt`):** Coordina la persistencia local (Room + DataStore) con el consumo remoto (Retrofit) usando bloques `try-catch` específicos (`HttpException`, `SocketTimeoutException`, `ConnectException`, `IOException`, `TeqRutaException`).

### 2.2 Clases, Herencia y Polimorfismo en el Dominio
1. **Jerarquía de Flota Vehicular (`model/VehiculoFlota.kt`):**
   - Clase base abstracta `VehiculoFlota(id, nombre, rendimientoKmLitro)` con cálculo base de combustible y contrato polimórfico `calcularBonificacionDesgaste(km)` y `descripcionPolitica()`.
   - `VehiculoEmpresa : VehiculoFlota` → bonificación desgaste `$0` (mantención corporativa).
   - `VehiculoParticular : VehiculoFlota` → sobreescribe `calcularBonificacionDesgaste()` aplicando bono por kilómetro recorrido (`$45/km`).
2. **Jerarquía de 4 Roles con Privilegios Diferenciados (`model/RolTeqmed.kt`):**
   - `sealed class RolTeqmed` heredada por `Tecnico`, `JefeTecnico`, `Finanzas` y `Administrador`.
   - Cada subclase sobreescribe polimórficamente `puedeRegistrarTraslados()`, `puedeValidarTraslados()`, `puedeVerCostos()`, `puedeAdministrarCatalogo()`, `puedeGestionarUsuarios()`, `puedeEliminarTraslados()` y `resumenPrivilegios()`.
3. **Jerarquía de Excepciones Específicas (`model/TeqRutaException.kt`):**
   - `CredencialesInvalidasException`, `UsuarioDuplicadoException`, `UsuarioNoEncontradoException`, `ReglaNegocioException` y `ServicioNoDisponibleException`.

---

## 3. Persistencia Local vs. Externa (Bien Diferenciada)

| Capa | Tecnología | Qué almacena y por qué |
| :--- | :--- | :--- |
| **Local relacional** | **Room (SQLite — `teqruta_local.db`)** | Tablas `traslados`, `destinos` y `vehiculos`. Permite trabajar 8+ horas en terreno sin señal con filtros, búsquedas y marcado `sincronizado = false`. |
| **Local preferencias** | **DataStore (`preferencias_teqruta_v2`)** | Sesión activa (ID, nombre, correo, rol, teléfono, cargo, URI foto perfil, token), modo online/offline, tarifa vigente, host backend y caché de `mindicador.cl`. |
| **Local archivos** | **Internal Storage (`filesDir/comprobantes/`)** | Fotografías de comprobantes y perfil capturadas vía `FileProvider` o `PickVisualMedia` (`PhotoStorage.kt`). |
| **Externa backend** | **Spring Data JPA (H2 persistente / MySQL XAMPP)** | Bases independientes por microservicio (`teqruta_usuarios_db`, `teqruta_catalogo_db`, `teqruta_traslados_db`) como fuente central corporativa. |

---

## 4. Microservicios Spring Boot (`backend/`)

| Microservicio | Puerto | Entidad JPA | Endpoints Principales |
| :--- | :-: | :--- | :--- |
| **`ms-usuarios`** | `8081` | `Usuario` | `POST /api/auth/login`, `POST /api/auth/register`, `POST /api/auth/recover/solicitar`, `POST /api/auth/recover`, `GET /api/usuarios`, `PUT /api/usuarios/{id}`, `PATCH /api/usuarios/{id}/perfil`, `DELETE /api/usuarios/{id}` |
| **`ms-catalogo`** | `8082` | `DestinoEntity`, `VehiculoEntity`, `TarifaEntity` | `GET/POST/DELETE /api/destinos`, `GET /api/vehiculos`, `GET/PUT /api/tarifa` |
| **`ms-traslados`** | `8083` | `TrasladoEntity` | `GET/POST /api/traslados`, `POST /api/traslados/sync`, `PATCH /api/traslados/{id}/validacion`, `DELETE /api/traslados/{id}`, `GET /api/traslados/resumen` |

---

## 5. Pruebas Unitarias, UI Tests y Cobertura JaCoCo (IE 3.2.1 — ≥ 80%)

| Suite | Framework | Pruebas | Qué valida |
| :--- | :--- | :-: | :--- |
| `ExampleUnitTest` | JUnit 5 | 5 | Fórmulas de combustible, desviación >20% y serialización |
| `PooYExcepcionesTest` | JUnit 5 | 3 | Herencia y polimorfismo (`VehiculoFlota`, `RolTeqmed`) y `TeqRutaException` |
| `ValidadoresTest` | JUnit 5 | 9 | Validación desacoplada de Login, Registro, Recuperación, Perfil, Traslado, Destino, Tarifa y clima |
| `TeqRutaRepositoryTest` | Kotest + MockK | 10 | Offline-first, 3 microservicios, APIs externas y manejo de `IOException`/`HttpException`/401/409/404 |
| `TeqRutaViewModelTest` | Kotest + MockK + Coroutines | 7 | Todos los flujos de usuario, privilegios de 4 roles, sincronización y navegación |
| `TeqRutaUiTest` | Compose UI Test | 5 | Renderizado y validaciones en Login, Registro, Recuperar Clave, Historial y Costos |
| Backend Spring Boot | JUnit 5 + Mockito | 13 | `UsuarioServiceTest` (8), `CatalogoServiceTest` (2), `TrasladoServiceTest` (3) |

**Cobertura medida con JaCoCo (`./gradlew testDebugUnitTest jacocoTestReport`):**
- **Líneas:** **92.2%** (`1501 / 1628`)
- **Instrucciones:** **90.8%** (`10214 / 11245`)
- **Métodos:** **86.6%** (`382 / 441`) · **Clases:** **100.0%** (`73 / 73`)
- Por paquete: `model/` **99.1%**, `viewmodel/` **93.8%**, `data/repository/` **85.7%**.

---

## 6. Firma y Empaquetado Release (IE 3.3.1)

- Keystore RSA 2048 bits: `teqruta-release.jks` (alias `teqruta_release`).
- Configuración en `app/build.gradle.kts` (`signingConfigs`, `isMinifyEnabled = true`, `isShrinkResources = true`) + `keystore.properties` + `app/proguard-rules.pro`.
- APK firmado verificado con `apksigner verify --print-certs release/TeqRuta-v2.0-signed.apk` (**2.0 MB**).
