# Guía de Entrenamiento para Defensa Individual EFT (80% de la Nota · 15 Minutos)

> **Regla crítica de la pauta EFT:**
> - **Sin IA ni apuntes externos** durante la defensa presencial (puedes anotar en una hoja tus pasos en la sala).
> - **Si la app no ejecuta al inicio**, los ítems posteriores obtienen **0 puntos**.
> - **Los 3 ítems que concentran el 47% de tu defensa son prácticos en vivo:**
>   1. `IE 3.1.4` (**20%**): Modificar en vivo una función que afecte **app móvil + microservicio o BD**.
>   2. `IE 3.2.2` (**15%**): Ejecutar y explicar en vivo una **prueba unitaria** (qué prueba, qué mockea, cómo valida).
>   3. `IE 3.1.3` (**12%**): Construir/agregar en vivo un **formulario o componente visual validado** en el flujo.

---

## 1. Checklist de Arranque en Laboratorio (antes de que comience el reloj)

1. Abre Terminal en `TeqRuta` y levanta los 3 microservicios Spring Boot:
   ```bash
   ./backend/iniciar-backend.sh
   ```
   Confirma en verde: `8081 UP`, `8082 UP`, `8083 UP`.
2. Abre en el navegador:
   - `http://localhost:8081/swagger-ui.html` (`ms-usuarios`)
   - `http://localhost:8083/swagger-ui.html` (`ms-traslados`)
   - `app/build/reports/jacoco/jacocoTestReport/html/index.html` (cobertura **92.2%**)
3. Abre **Android Studio** con `TeqRuta`, enciende el emulador `medium_phone` y ejecuta **Run (▶)** para comprobar que abre en `LoginScreen` mostrando `Backend Spring Boot conectado (10.0.2.2:8081)`.

---

## 2. Guión Cronometrado de 15 Minutos (Cubre los 13 Indicadores de Presentación)

### Minutos 0–2 · Arquitectura, POO y Colaboración (`IE 2.3.2` 5% · `IE 3.3.2` 7%)
- Muestra carpetas de Android Studio (`model/`, `data/local/`, `data/remote/`, `data/repository/`, `navigation/`, `ui/screen/`, `viewmodel/`) y `backend/` (`ms-usuarios`, `ms-catalogo`, `ms-traslados`).
- **Explica POO (Herencia + Polimorfismo):**
  - Abre `model/VehiculoFlota.kt`: clase abstracta `VehiculoFlota`, heredada por `VehiculoEmpresa` (bono `$0`) y `VehiculoParticular` (sobreescribe `calcularBonificacionDesgaste()` con `$45/km`).
  - Abre `model/RolTeqmed.kt`: `sealed class RolTeqmed` con los **4 roles diferenciados** (`Tecnico`, `JefeTecnico`, `Finanzas`, `Administrador`) sobreescribiendo sus permisos.
- **Explica GitHub y Trello:** muestra `git log` / commits y el tablero Trello con las tareas por etapa.

### Minutos 2–5 · Demo Flujos de Cuenta, 4 Roles, Material 3 y Excepciones (`IE 3.1.1` 5% · `IE 1.3.1` 4%)
1. En **Login**, presiona **Ingresar** vacío → muestra íconos rojos `Icons.Rounded.Error` y `supportingText` desde `Validadores.kt` (lógica separada de la UI).
2. Toca **Crear cuenta** (`RegistroScreen`) o **¿Olvidaste tu clave?** (`RecuperarClaveScreen`):
   - En **Recuperar clave**, ingresa un correo inexistente (ej. `noexiste@teqmed.cl`) → demuestra **manejo de excepción específica (`404` → `UsuarioNoEncontradoException`)** con mensaje claro en la UI.
   - Luego ingresa `n.ruiz@teqmed.cl` → genera código de 6 dígitos en `ms-usuarios` y muestra el paso 2 animado (`AnimatedVisibility`).
3. Vuelve a Login, selecciona **Técnico**, toca **Autocompletar demo (Técnico)** e ingresa.
4. En **Inicio**, demuestra los **4 roles** tocando el selector superior (`Técnico | Jefe | Finanzas | Admin`) y muestra cómo **cambian en vivo los botones y la barra inferior** (`Finanzas` oculta *Registrar* y habilita *Costos*; `Administrador` habilita *Tarifas* y *Gestión de Roles* en *Perfil*).
5. Abre **Mi Perfil** (`PerfilScreen`), edita el teléfono/cargo y guarda (`PUT /api/usuarios/{id}` + DataStore).

### Minutos 5–8 · Persistencia Local, Recursos Nativos y Microservicios + API Externa (`IE 2.3.1` 5% · `IE 2.4.1/2.4.2` 10% · `IE 3.1.2` 7%)
1. En **Inicio**, muestra los **3 microservicios en verde** y las **2 APIs externas** (`mindicador.cl` UF/USD y `Open-Meteo` clima).
2. Toca el botón animado **En Línea → Offline** (`animateColorAsState` + `AnimatedVisibility`).
3. Entra a **Registrar**:
   - Elige *Centro de Diálisis Chillán* y vehículo *Chevrolet Sail (Particular)* → muestra el clima Open-Meteo y la política polimórfica de `VehiculoParticular`.
   - Ingresa `260 km` → aparece la alerta animada de desviación >20%.
   - **Recurso Nativo 1 (GPS):** toca **Capturar GPS Actual + Clima** (explica permisos `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`).
   - **Recurso Nativo 2 (Cámara/Galería):** toca **Cámara** o **Galería** (explica `CAMERA`, `FileProvider`, `PhotoStorage` en `filesDir/comprobantes/` y el componente circular `ImagenInteligente`).
   - Guarda → queda en **Room SQLite** como **Pendiente Offline**.
4. Toca **Sincronizar** → envía `POST /api/traslados/sync` a `ms-traslados:8083` y compruébalo en **Swagger (`GET /api/traslados`)**.
5. Cambia a rol **Jefe Técnico** → entra al detalle del traslado (`Screen.DetalleTraslado(id)`) y presiona **Validar** (`PATCH /api/traslados/{id}/validacion`).

### Minutos 8–10 · Pruebas Unitarias y APK Firmado (`IE 3.2.1` 5% · `IE 3.2.2` 15% · `IE 3.3.1` 5%)
1. Abre `app/src/test/java/com/example/teqruta/TeqRutaRepositoryTest.kt` o `TeqRutaViewModelTest.kt` y **ejecuta en vivo**:
   ```bash
   ./gradlew testDebugUnitTest jacocoTestReport
   ```
   - Explica: **¿qué se prueba?** (autenticación, registro, recuperación, offline-first, desviación >20%, APIs externas), **¿qué se mockea?** (`mockk<UsuariosApiService>()`, `mockk<MindicadorApiService>()`, DAOs con `coEvery`), **¿qué se valida?** (`shouldBe`, `coVerify`) y muestra la cobertura **92.2%** en el reporte JaCoCo.
2. Muestra `app/build.gradle.kts` (`signingConfigs` + `proguard-rules.pro`), `teqruta-release.jks` y verifica en terminal:
   ```bash
   apksigner verify --print-certs release/TeqRuta-v2.0-signed.apk
   ```

### Minutos 10–15 · Modificaciones en Tiempo Real (`IE 3.1.3` 12% · `IE 3.1.4` 20%)
Sigue las recetas memorizables de la sección siguiente según lo que te pida el docente.

---

## 3. Recetas Rápidas para las Modificaciones en Vivo (¡Practica estas 4 antes del examen!)

### Receta A — `IE 3.1.3` (12%): Agregar un nuevo campo validado o componente visual
**Ejemplo:** *"Agrega un campo `patente` o `observación técnica` validado al formulario de Registro o Traslado"* (o *"agrega una nueva tarjeta de resumen"*):
1. **Estado y Errores (`model/`):** agrega `val campo: String = ""` en el `*UiState` (ej. `TrasladoUiState.kt`) y `val campo: String? = null` en `*Errores` (ej. `TrasladoErrores.kt`).
2. **Validación fuera de UI (`model/Validadores.kt`):** agrega la regla en `validarTraslado()` / `validarRegistro()` / `validarPerfil()` y agrégala a `tieneErrores()`.
3. **Handler en ViewModel (`viewmodel/TeqRutaViewModel.kt`):** agrega `fun onCampoChange(v: String) { _trasladoForm.update { it.copy(campo = v, errores = it.errores.copy(campo = null)) } }`.
4. **Campo en Screen (`ui/screen/...`):** agrega un `OutlinedTextField` con `isError`, `trailingIcon` (`Icons.Rounded.Error`) y `supportingText`, y vuelve a ejecutar **Run (▶)**.

### Receta B — `IE 3.1.4` (20% — ¡El ítem más valioso!): Cambio que afecta App Móvil + Microservicio / BD
**Ejemplo 1 — Cambiar regla de negocio en Frontend y Backend (ej. umbral de desviación de 20% a 15%):**
1. **Android:** `app/src/main/java/com/example/teqruta/model/Traslado.kt` línea 75 → cambia `1.20` por `1.15`.
2. **Backend `ms-traslados`:** `backend/ms-traslados/src/main/java/com/teqmed/teqruta/traslados/service/TrasladoService.java` línea 156 → cambia `1.20` por `1.15`.
3. Recompila y reinicia backend (`cd backend && mvn -q package -DskipTests && ./detener-backend.sh && ./iniciar-backend.sh`) + Run en Android Studio → crea un viaje con +18% km y demuestra que **tanto Android como Swagger (`ms-traslados`)** ahora marcan `tieneDesviacion: true`.

**Ejemplo 2 — Agregar un campo nuevo que viaje desde Android hasta la BD de Spring Boot (ej. `sede` en `Usuario` o `notas` en `Destino`):**
1. **Entidad + DTO Backend:** agrega el campo en `Usuario.java` / `DestinoEntity.java` y en el DTO (`UpdatePerfilRequest.java` / `DestinoDto.java`) + setter en `*Service.java`.
2. **DTO Android + Repository:** agrega el `@SerializedName("...")` en `BackendDtos.kt` y pásalo en `TeqRutaRepository.kt`.
3. **UI + ViewModel:** muéstralo/edítalo en la pantalla correspondiente, reinicia backend y valida en Swagger que quedó persistido en BD.

### Receta C — `IE 2.3.1` (5%): Modificar almacenamiento local (Room o DataStore) en vivo
- **Dónde tocar Room:** `data/local/TeqRutaDaos.kt` (ej. agregar `@Query("SELECT * FROM traslados WHERE tieneDesviacion = 1")` o `@Query("DELETE FROM traslados WHERE sincronizado = 1")`) y exponerlo en `TeqRutaRepository.kt`.
- **Dónde tocar DataStore:** `data/TeqRutaDataStore.kt` (agregar `private val MI_KEY = stringPreferencesKey("mi_key")`, un `suspend fun guardar...` con `context.dataStore.edit` y un `fun obtener...(): Flow<...>`).

### Receta D — `IE 2.4.2` (5%): Ajustar la presentación del recurso nativo en vivo
- **Foto (`ImagenInteligente`):** abre `ui/components/ImagenInteligente.kt` → puedes cambiar en 5 segundos el tamaño (`size = 180.dp`), la forma (`RoundedCornerShape(16.dp)` en vez de `CircleShape`) o el borde (`border(3.dp, MaterialTheme.colorScheme.primary, ...)`).
- **GPS:** abre `ui/screen/RegistrarTrasladoScreen.kt` (función `obtenerUbicacionActual()`) para ajustar el formato de coordenadas o mostrar un badge visual con las coordenadas capturadas.

---

## 4. Respuestas Clave a Preguntas Frecuentes del Docente
1. **¿Dónde aplicas Herencia y Polimorfismo?**  
   En `VehiculoFlota` (`VehiculoEmpresa` y `VehiculoParticular` sobreescriben `calcularBonificacionDesgaste()` y `descripcionPolitica()`) y en `RolTeqmed` (los 4 roles heredan de `RolTeqmed` y sobreescriben sus métodos de permisos).
2. **¿Cómo manejas excepciones sin que la app se caiga?**  
   En `TeqRutaRepositoryImpl` usamos bloques `try-catch` específicos para `HttpException`, `SocketTimeoutException`, `ConnectException`, `IOException` y nuestras excepciones de dominio (`TeqRutaException`), devolviendo mensajes claros al usuario vía `StateFlow` / `SnackbarHost` y manteniendo el respaldo offline en Room.
3. **¿Cómo diferencias almacenamiento local y externo?**  
   Local: **Room** (tablas relacionales offline) + **DataStore** (sesión, configuración, caché APIs) + `filesDir` (fotos). Externo: bases de datos JPA independientes en cada microservicio Spring Boot (`8081`, `8082`, `8083`).
4. **¿Qué diferencia hay entre el `RetrofitService` de API externa y los microservicios propios?**  
   En `RetrofitProvider.kt` usamos `baseUrl` públicas HTTPS fijas para `mindicador.cl` y `Open-Meteo` (`ExternalApiServices.kt`, solo `GET`), mientras que nuestros 3 microservicios (`BackendApiServices.kt`) usan el host configurable (`10.0.2.2` o IP LAN) en puertos `8081/8082/8083` con operaciones CRUD completas (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`).
5. **¿Cómo sabes que tus pruebas cubren más del 80% de la lógica?**  
   Con el plugin **JaCoCo** configurado en `app/build.gradle.kts` (`./gradlew testDebugUnitTest jacocoTestReport`), que mide **92.2% de líneas** y **90.8% de instrucciones** en `model/`, `viewmodel/` y `data/repository/`.
