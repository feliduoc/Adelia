<div align="center">

# [Adelia 🐧]


[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android Studio](https://img.shields.io/badge/Android_Studio-4285F4?style=for-the-badge&logo=androidstudio&logoColor=white)](https://developer.android.com/studio)
[![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org/)

</div>


# ¿que es adelia?
Adelia es una aplicacion de notas diseñada para entornos de trabajo y obras de construcion (trabajos en general)

## Backend

La app funciona de forma local y, si los servicios están encendidos, sincroniza
las obras con un backend de microservicios Spring Boot:

```bash
./gradlew -p backend :obras-service:bootRun
./gradlew -p backend :media-service:bootRun
./gradlew -p backend :gateway:bootRun
```

Requiere JDK 21. El gateway queda en `http://localhost:8080` y la app usa
`http://10.0.2.2:8080/` por defecto en el emulador. Instrucciones completas,
endpoints y configuración para un teléfono físico en
[`backend/README.md`](backend/README.md).








## equipo de desarrollo

<div align="center">
<table>
<tr>
<td align="center">
<a href="https://github.com/feliduoc">
<img src="https://github.com/feliduoc.png" width="100" style="border-radius:50%"><br>
<strong> Felipe Cea </strong><br>
</a>
</td>
<td align="center">
<a href="https://github.com/nicchavez-duocuc">
<img src="https://github.com/hanamii14.png" width="100" style="border-radius:50%"><br>
<strong>Nicolas Chávez</strong><br>
