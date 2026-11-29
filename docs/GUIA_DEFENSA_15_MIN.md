# Guía Personal de Defensa Individual (15 Minutos) — TeqRuta

> **Recuerda las 2 reglas de oro de la rúbrica:**
> 1. La app **debe ejecutar sin errores** desde el minuto 1 (ten backend + emulador ya levantados antes de que te llamen).
> 2. La evaluación es **individual**: debes explicar con tus palabras cada capa y saber dónde hacer un cambio rápido si el docente lo pide.

---

## Checklist Previo (5 minutos antes de pasar)

1. Abre Terminal y levanta los 3 microservicios:
   ```bash
   cd ~/Downloads/TeqRuta
   ./backend/iniciar-backend.sh
   ```
   Verifica que salgan los 3 checks verdes (`8081 UP`, `8082 UP`, `8083 UP`).
2. Abre en el navegador `http://localhost:8083/swagger-ui.html` (para mostrar en vivo que los traslados llegan realmente al servidor).
3. Abre **Android Studio** con la carpeta `TeqRuta` y deja el emulador `medium_phone` encendido con la app ya compilada.
4. Ten a mano el APK firmado en `app/build/outputs/apk/release/app-release.apk`.

---

## Guión Sugerido de 15 Minutos

### Minutos 0–2: Contexto y Arquitectura
- **Qué decir:** *"TeqRuta resuelve el control de traslados en terreno para TEQMED SpA en Biobío y Araucanía. Usé arquitectura MVVM + Repository con enfoque Offline-First: la app persiste todo localmente en Room + DataStore, se sincroniza con 3 microservicios Spring Boot (`ms-usuarios`, `ms-catalogo`, `ms-traslados`) y consume 2 APIs externas reales (`mindicador.cl` y `Open-Meteo`)."*

### Minutos 2–5: Demo en Vivo — Login, Dashboard y APIs Externas
1. En **Login**, presiona **Ingresar** vacío para demostrar las **validaciones por campo** (regex de email, clave >= 6, consentimiento Ley 19.628).
2. Toca **"Autocompletar credenciales demo"** -> **Ingresar** (muestra autenticación real contra `ms-usuarios:8081`).
3. En **Inicio**:
   - Muestra los **3 badges verdes** de los microservicios Spring Boot (`Usuarios :8081`, `Catálogo :8082`, `Traslados :8083`).
   - Muestra los valores en vivo de **UF y Dólar (`mindicador.cl`)** y el **clima en terreno (`Open-Meteo`)**.

### Minutos 5–9: Demo Estrella — Modo Offline + GPS/Foto + Sincronización con Spring Boot
1. En **Inicio**, toca el botón verde **En Línea** -> cambia animado a naranja **Offline** (*"simula que el técnico quedó sin señal camino a Chillán"*).
2. Entra a **Registrar**:
   - Selecciona *Centro de Diálisis Chillán* en el dropdown Material 3 (fíjate cómo cambia automáticamente el clima en ruta y el peaje sugerido).
   - Ingresa una hora inválida o `km = 0` para mostrar la validación; luego ingresa `260 km` -> muestra la **alerta animada de desviación >20%** y el cálculo centralizado en `$CLP`.
   - Captura GPS / Foto -> toca **Guardar**.
3. En **Historial**: el viaje aparece con badge naranja **"Pendiente Offline"** (guardado en Room SQLite).
4. Toca el botón **Sincronizar** (o vuelve a **En Línea**): la app envía el viaje en lote a `POST http://10.0.2.2:8083/api/traslados/sync` y cambia a **"Sincronizado"**.
5. Abre Swagger (`localhost:8083/swagger-ui.html`) -> `GET /api/traslados` -> **Execute**: muestra al profesor que el viaje recién creado está persistido en el microservicio Spring Boot.

### Minutos 9–12: Roles, Detalle, Reportes Financieros y Catastro
1. Cambia el perfil en **Inicio** a **Jefe** -> entra a **Historial** -> toca un viaje para abrir **`DetalleTrasladoScreen`** (demuestra navegación con parámetro `trasladoId`).
2. Escribe una observación de auditoría y presiona **Validar** -> se actualiza local y remotamente (`PATCH /api/traslados/{id}/validacion`).
3. Muestra **Costos**: barras proporcionales por Cliente, Técnico y Vehículo + equivalencia del gasto total en **UF y USD** con datos de `mindicador.cl`.
4. Muestra **Tarifas**: actualiza tarifa desde `mindicador.cl` y agrega un nuevo hospital al catastro (se persiste en Room y `ms-catalogo`).

### Minutos 12–15: Pruebas Unitarias y APK Firmado
1. Muestra y ejecuta en Android Studio o Terminal:
   ```bash
   ./gradlew testDebugUnitTest
   ```
   *(Muestra los tests pasando en verde: cálculos, validadores y ViewModel con corrutinas).*
2. Muestra los tests del backend (`cd backend && mvn test`).
3. Muestra `app/build.gradle.kts` (`signingConfigs` + `keystore.properties` ignorado en `.gitignore`) y el APK firmado en `app/build/outputs/apk/release/app-release.apk`.

---

## Mapa Rápido para Modificaciones en Vivo (si el profesor te pide cambiar código)

| Si el profesor te pide... | Dónde ir exactamente |
| :--- | :--- |
| Cambiar el porcentaje de desviación (ej. de 20% a 15%) | `app/.../model/Traslado.kt` (`detectarDesviacion`, `1.20` -> `1.15`) y `backend/ms-traslados/.../TrasladoService.java` (`1.20` -> `1.15`). |
| Cambiar colores corporativos Material 3 | `app/.../ui/theme/Color.kt` (`AzulMedico40`, `VerdeClinico40`). |
| Cambiar validación de longitud de contraseña o rango de tarifa | `app/.../model/Validadores.kt` (`validarLogin`, `validarTarifa`). |
| Agregar un nuevo destino o vehículo inicial | `app/.../data/repository/TeqRutaRepository.kt` (`destinosIniciales`) y `backend/ms-catalogo/.../DataSeeder.java`. |
| Explicar cómo funciona la persistencia local | `app/.../data/local/TeqRutaDatabase.kt` + `TeqRutaDaos.kt` (Room) y `data/TeqRutaDataStore.kt` (DataStore). |
| Explicar adaptabilidad (Guía 9) y navegación (Guía 10) | `ui/utils/WindowSizeUtils.kt`, `navigation/Screen.kt`, `navigation/NavigationEvent.kt` y `AppNavigation.kt` (`NavigationBar` vs `NavigationRail` + `ModalNavigationDrawer`). |
| Explicar el componente de cámara (Guía 13) | `ui/components/ImagenInteligente.kt` y `util/PhotoStorage.kt`. |
| Explicar testing híbrido (Guía 15) | `src/test/.../TeqRutaRepositoryTest.kt` y `TeqRutaViewModelTest.kt` (Kotest + MockK + JUnit 5) y `src/androidTest/.../TeqRutaUiTest.kt` (Compose UI Test). |
| Explicar cómo se conecta Android con Spring Boot | `app/.../data/remote/RetrofitProvider.kt` + `BackendApiServices.kt` + `TeqRutaRepositoryImpl.kt`. |
| Explicar cómo se consume una API externa | `app/.../data/remote/ExternalApiServices.kt` (`mindicador.cl` y `Open-Meteo`). |
| Explicar la firma del APK | `app/build.gradle.kts` (`signingConfigs`), `app/proguard-rules.pro` y `keystore.properties.example`. |
