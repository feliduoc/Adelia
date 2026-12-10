<div align="center">

# Adelia 🐧

**Gestión de obras y bitácora de terreno, directo desde tu teléfono.**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android Studio](https://img.shields.io/badge/Android_Studio-4285F4?style=for-the-badge&logo=androidstudio&logoColor=white)](https://developer.android.com/studio)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-2026.02.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org/)

</div>

---

## ¿Qué es Adelia?

Adelia es una aplicación Android de **gestión de obras y registro de terreno**. Permite crear obras, definir su dotación de personal, equipamiento y materiales, y dejar una bitácora de lo que ocurre durante la jornada mediante **notas de texto, fotos y notas de voz**.

Con esos mismos recursos, Adelia genera un **informe de costos estimado** de la obra, considerando horas trabajadas, tarifas de mano de obra y equipos, merma de materiales, gastos generales, utilidad e IVA.

Está pensada para trabajos de construcción y, en general, para cualquier labor en terreno donde se necesite dejar constancia de lo realizado y estimar su costo.

> Aplicación **100 % offline**: toda la información se guarda localmente en el dispositivo. Si el backend está encendido, las obras también se sincronizan con los servicios descritos más abajo.

<div align="center">

<img src="evidencia.png" alt="Captura de Adelia" width="320">

</div>

---

## Funcionalidades

### Obras
- Crear obras con nombre, fecha, hora de inicio/fin y ubicación.
- Listado de todas las obras guardadas y acceso rápido a cada una.
- Renombrar una obra desde su pantalla de detalle.

### Recursos de la obra
- **Personal**: cantidad por equipo de trabajo y categoría (Administración, Supervisión, Capataz, Maestro, Ayudante).
- **Equipamiento**: maquinaria pesada, maquinaria liviana, herramienta, vehículo, equipo auxiliar u otro, con cantidad.
- **Materiales**: nombre, unidad (unidad, saco, kg, tonelada, m, m², m³, L, caja), cantidad y precio unitario.

### Bitácora de sucesos
- Registrar entradas de texto con la hora del dispositivo.
- Adjuntar **fotos** tomadas con la cámara (CameraX) o **notas de voz** grabadas en el momento.
- Agregar adjuntos a un suceso ya existente.
- Cada suceso muestra su hora y sus adjuntos en una línea de tiempo.

### Informe de costos
- Duración calculada automáticamente a partir de la hora de inicio y fin.
- Mano de obra según cantidad, horas y tarifa por categoría.
- Herramienta menor como porcentaje de la mano de obra.
- Equipamiento según horas y tarifa por tipo.
- Materiales con porcentaje de merma.
- Gastos generales, utilidad e IVA configurables.
- Tarifas y porcentajes editables desde **Configuración de costos**.

### Permisos
- **Cámara** (`CAMERA`) para fotografiar sucesos.
- **Micrófono** (`RECORD_AUDIO`) para notas de voz.
- Ambos se solicitan en tiempo de ejecución y son opcionales.

---

## Cómo se calcula el informe

| Concepto | Fórmula |
| --- | --- |
| Subtotal personal | `cantidad × horas × tarifa por categoría` |
| Herramienta menor | `subtotal personal × % herramienta menor` |
| Subtotal equipamiento | `cantidad × horas × tarifa por tipo` (la herramienta se cobra vía herramienta menor) |
| Subtotal materiales | `cantidad × precio unitario × (1 + % merma)` |
| Costo directo | `personal + herramienta menor + equipamiento + materiales` |
| Gastos generales | `costo directo × % gastos generales` |
| Utilidad | `(costo directo + gastos generales) × % utilidad` |
| Subtotal neto | `costo directo + gastos generales + utilidad` |
| IVA | `subtotal neto × % IVA` |
| **Total** | `subtotal neto + IVA` |

Los valores por defecto (tarifas por hora, 3 % herramienta menor, 8 % gastos generales, 10 % utilidad, 19 % IVA y 5 % merma) son referenciales y se pueden ajustar desde la app.

---

## Tecnologías

| Área | Herramienta |
| --- | --- |
| Lenguaje | Kotlin 2.2.10 |
| UI | Jetpack Compose + Material 3 |
| Arquitectura | MVVM con `ViewModel` + `StateFlow` |
| Cámara | AndroidX CameraX 1.4.2 |
| Audio | `MediaRecorder` (API nativa de Android) |
| Persistencia | Archivo JSON en almacenamiento interno (`obras.json`) |
| Backend | Microservicios Spring Boot (opcional) |
| Build | Gradle + Android Gradle Plugin 9.3.3 |
| IDE | Android Studio |

### Arquitectura

La app sigue una arquitectura **MVVM** con una sola `Activity` y navegación manual entre pantallas:

```
UI (Compose) ── observa ──> AdeliaViewModel ──> ObrasRepository
     │                          │                     │
     └──── eventos ─────────────┘                     └── ObrasRepositoryArchivo
                                                          (JSON en filesDir)
```

- **`AdeliaViewModel`** concentra el estado y las acciones del usuario.
- **`AdeliaUiState`** expone el estado inmutable que consumen las pantallas.
- **`ObrasRepository`** define el contrato de datos; **`ObrasRepositoryArchivo`** lo implementa con un archivo JSON local (escritura atómica mediante archivo temporal).
- **`CalculadoraInforme`** es una utilidad pura y testeable que genera el informe de costos.

---

## Estructura del proyecto

```
app/src/main/java/com/example/grupo_5_biosur/
├── data/
│   ├── local/          # Grabación de audio y utilidades de archivos
│   ├── model/          # Obra, PersonalObra, EquipamientoObra, MaterialObra,
│   │                   # Suceso, Entry, ConfiguracionCostos, InformeObra...
│   └── repository/     # Contrato e implementación JSON del repositorio
├── media/              # Soporte de archivos y audio
├── model/              # Modelos y utilidades base
├── ui/
│   ├── components/     # Componentes reutilizables (FAB, tarjetas, barras)
│   ├── screens/        # Obras, Obra, NuevaObra, GestionObra, Informe, Costos, Cámara
│   ├── state/          # Estado de UI y pantallas
│   ├── theme/          # Colores, tipografía y tema Material 3
│   ├── viewmodel/      # AdeliaViewModel
│   ├── AdeliaApp.kt    # Navegación y diálogos globales
│   └── MainActivity.kt
└── util/               # Cálculo de informe, fechas, moneda, IDs
```

---

## Cómo ejecutar el proyecto

### Requisitos

- **Android Studio** reciente (con soporte para AGP 9.3.3).
- **JDK 17** o superior (Gradle 9.5 puede descargar automáticamente el toolchain JDK 25).
- Android SDK con **API 37** instalado.
- Un dispositivo o emulador con **Android 7.0 (API 24)** o superior.

### Clonar y compilar

```bash
git clone https://github.com/feliduoc/Adelia.git
cd Adelia
```

En Linux/macOS:

```bash
./gradlew assembleDebug
```

En Windows:

```powershell
.\gradlew.bat assembleDebug
```

También puedes abrir la carpeta del proyecto en Android Studio y presionar el botón **Run**.

### Instalar el APK de debug

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Ejecutar los tests

```bash
# Tests unitarios (incluye CalculadoraInformeTest)
./gradlew testDebugUnitTest

# Tests instrumentados (requiere dispositivo/emulador conectado)
./gradlew connectedAndroidTest
```

---

## Backend

La app funciona de forma local y, si los servicios están encendidos, sincroniza las obras con un backend de microservicios Spring Boot:

```bash
./gradlew -p backend :obras-service:bootRun
./gradlew -p backend :media-service:bootRun
./gradlew -p backend :gateway:bootRun
```

Requiere **JDK 21**. El gateway queda en `http://localhost:8080` y la app usa `http://10.0.2.2:8080/` por defecto en el emulador.

Instrucciones completas, endpoints y configuración para un teléfono físico en `backend/README.md`.

---


## Equipo de desarrollo

<div align="center">
<table>
<tr>
<td align="center">
<a href="https://github.com/feliduoc">
<img src="https://github.com/feliduoc.png" width="100" style="border-radius:50%"><br>
<strong>Felipe Cea</strong><br>
</a>
</td>
<td align="center">
<a href="https://github.com/nicchavez-duocuc">
<img src="https://github.com/nicchavez-duocuc.png" width="100" style="border-radius:50%"><br>
<strong>Nicolás Chávez</strong><br>
</a>
</td>
</tr>
</table>
</div>

Proyecto académico — **Grupo 5 · Biosur**.

---

## Ideas a futuro

- [ ] Exportar el informe a PDF o compartirlo.
- [ ] Búsqueda y filtros en el listado de obras.
- [ ] Respaldo y restauración de los datos.
- [ ] Firma o aprobación del informe por parte del cliente.
