# VITAIROS Industrial AI (`VitairosApp`)

Aplicación móvil Android (*offline-first*) diseñada para la captura estructurada de reportes operacionales en faenas mineras e industriales bajo condiciones de conectividad intermitente, construida con **Kotlin**, **Jetpack Compose**, arquitectura **MVVM + Clean Architecture**, persistencia local en **Room SQLite** y pruebas unitarias con **Kotest**.

---

## 1. Nombre del Proyecto
**VITAIROS Industrial AI** (`cl.vitairos.industrial`) — Terminal Móvil Operacional.

---

## 2. Integrantes del Equipo
* **Arlette Patiño**
* **Victoria Ortega**

---

## 3. Funcionalidades Principales

* **Autenticación por Roles y Sesión Segura:** Inicio de sesión diferenciado para **Operador de Terreno** y **Supervisor de Planta**, persistiendo únicamente el `user_id` mediante **Jetpack DataStore** (`SessionDataStore`) sin almacenar contraseñas en texto plano.
* **Dashboard Operacional y Conectividad en Vivo:** Muestra el estado de red en tiempo real (`ConnectivityObserver` con `ConnectivityManager`), métricas reactivas desde **Room DB** (*En cola*, *Sync OK*, *Observados*) y actividad reciente.
* **Banner de Clima en Faena (API Externa):** Ubicado exclusivamente en `DashboardScreen` (`WeatherBanner`), consulta el clima actual vía **Open-Meteo**, alerta visualmente en color **Cobre** ante condiciones adversas (viento $\ge 40\text{ km/h}$ o clima severo), permite actualización manual y mantiene caché en memoria para modo offline.
* **Creación de Reportes y Adjuntos Privados:** Formulario validado con catálogos cerrados (*Tipo de Reporte*, *Proceso Asociado*, *Turno Operacional*), observaciones y adjuntos (cámara, galería o PDF) almacenados en el espacio privado de la app (`PrivateFileStore`, máximo 5 archivos por reporte).
* **Persistencia Offline-First y Cola de Sincronización:** Guardado local inmediato en **Room** (`ReportEntity`, `AttachmentEntity`, `SyncAttemptEntity`). Los envíos pendientes se procesan con **WorkManager** (`SyncScheduler`) aplicando reintentos automáticos con *backoff* exponencial (**5s, 15s, 30s**) y opción de reintento manual.
* **Historial, Trazabilidad y Supervisión:** Búsqueda, filtros por estado y vista de detalle con el registro histórico de cada intento de sincronización (`sync_attempts`). El perfil Supervisor permite marcar reportes como *Observado / Requiere corrección*.
* **Identidad Visual Oficial:** Implementación estricta de los 8 colores oficiales de VITAIROS (`Verde Noche`, `Verde Profundo`, `Verde Mineral`, `Hueso`, `Niebla`, `Cobre`, `Oro`, `Acero`).
* **Suite de Pruebas Unitarias con Kotest:** 47 pruebas unitarias en 14 suites (`StringSpec`, `FunSpec`, `BehaviorSpec`) cubriendo reglas de negocio, mappers, repositorios, API de clima y ViewModels.

---

## 4. Endpoints Utilizados

### API Externa de Clima — Open-Meteo
* **Método:** `GET`
* **Endpoint:**
  ```text
  https://api.open-meteo.com/v1/forecast?latitude={latitude}&longitude={longitude}&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m
  ```
* **Autenticación:** No requiere API Key (API pública).
* **Implementación:** [OpenMeteoWeatherDataSource.kt](app/src/main/java/cl/vitairos/industrial/data/remote/OpenMeteoWeatherDataSource.kt) mediante `HttpURLConnection` + `kotlinx.serialization`, con respaldo offline en [WeatherRepositoryImpl.kt](app/src/main/java/cl/vitairos/industrial/data/repository/WeatherRepositoryImpl.kt).

### Microservicio / API Mock de Reportes — Vercel Cloud
* **Método:** `POST`
* **Endpoint:**
  ```text
  https://vitairos-api.vercel.app/api/reports
  ```
* **Payload:** JSON serializado de `ReportUploadRequest` (`reportId`, `typeId`, `processId`, `userId`, `createdAtMillis`, `status`, `version`, `attachmentRefs`).
* **Implementación:** [MockReportApi.kt](app/src/main/java/cl/vitairos/industrial/data/remote/MockReportApi.kt) mediante `HttpURLConnection`, con soporte de simulación local (`useVercelCloud = false`) y simulación de fallos (`simulateFailure = true`) para validar la política de reintentos.

---

## 5. Pasos para Ejecutar el Proyecto

### Requisitos Previos
* **Android Studio** (versión reciente compatible con AGP 9.2.1 / Kotlin 2.x).
* **JDK 17** o superior.
* **Android SDK** (compileSdk 37, minSdk 26 / Android 8.0+).

### Ejecución desde Android Studio
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/arpatino/VitairosApp.git
   cd VitairosApp
   ```
2. Abrir la carpeta `VitairosApp` en **Android Studio** y esperar a que Gradle sincronice las dependencias (Android Studio generará automáticamente `local.properties` con la ruta del SDK).
3. Seleccionar un emulador o dispositivo físico con Android 8.0+ y presionar **Run (`Shift + F10`)**.

### Compilación y Pruebas por Consola (PowerShell)
* **Compilar APK Debug:**
  ```powershell
  .\gradlew.bat assembleDebug
  ```
  El APK generado queda en `app/build/outputs/apk/debug/app-debug.apk`.
* **Ejecutar Pruebas Unitarias (Kotest):**
  ```powershell
  .\gradlew.bat testDebugUnitTest --rerun-tasks
  ```
  El reporte HTML detallado se genera en `app/build/reports/tests/testDebugUnitTest/index.html`.

### Credenciales de Prueba (Demo)
| Rol | Usuario | Contraseña | Acceso |
| :--- | :--- | :--- | :--- |
| **Operador de Terreno** | `u-operador` | `operador123` | Creación de reportes, adjuntos, telemetría y cola local. |
| **Supervisor de Planta** | `u-supervisor` | `supervisor123` | Revisión de historial, auditoría de intentos y observaciones. |

---

## 6. Avances del Proyecto

* Implementación de autenticación por roles y persistencia segura de sesión.
* Desarrollo del dashboard operacional con conectividad y métricas en tiempo real.
* Integración del formulario de reportes, adjuntos privados y persistencia local offline-first.
* Incorporación de sincronización automática y manual mediante WorkManager.
* Construcción del historial de reportes, trazabilidad y flujo de supervisión.
* Integración del clima de faena mediante Open-Meteo y ampliación de la suite de pruebas con Kotest.

---

## 7. Captura del APK Firmado y Archivo `.jks`

> **Nota:** Para generar el APK firmado en Android Studio: `Build > Generate Signed Bundle / APK... > APK`, crear o seleccionar el almacén de claves (`.jks`) y compilar la variante `release`.

<!-- Reemplazar o guardar la captura con este nombre en la carpeta docs/ -->
![Captura del APK firmado y archivo .jks](docs/captura_apk_jks.png)
