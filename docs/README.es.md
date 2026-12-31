# Galaxy Shutter Mute Manager

<img src="../design/launcher.svg" width="96" alt="App icon">

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [**Español**](README.es.md)

Galaxy Shutter Mute Manager utiliza Shizuku para ayudarte a instalar, actualizar y conceder los permisos necesarios a [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute).

## Obtener o actualizar el Manager

Puedes instalar o actualizar a la última versión desde [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) o descargando e instalando el APK firmado desde [GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases).

## Requisitos

- Un dispositivo Samsung Galaxy con Android 8.0 o posterior (solo `arm64-v8a`, `minSdk 26`, `targetSdk 37`).
- [Shizuku](https://shizuku.rikka.app/) (v11 o posterior) en ejecución y con acceso concedido al Manager.
- Conexión a internet para consultar lanzamientos y descargar APK.

## Instalar o actualizar Galaxy Shutter Mute

1. Inicia Shizuku, abre Galaxy Shutter Mute Manager y concédele acceso a Shizuku.
2. Toca **Instalar Galaxy Shutter Mute** o **Actualizar**. Para usar un APK guardado en tu dispositivo, toca **Instalar desde archivo APK** y selecciona el archivo.
3. Tras la instalación, toca **Abrir Galaxy Shutter Mute**. **En Galaxy Shutter Mute v1.2 o posterior, concede acceso a Shizuku también dentro de la aplicación principal.**

### Origen del APK, comparación de versiones y verificación de firma

- El Manager revisa hasta cinco páginas de lanzamientos para mostrar la última versión pública con APK adjunto (omite borradores) y detecta actualizaciones mediante comparación de versiones **SemVer 2.0.0**.
- Cuando las notas de la versión contienen secciones en varios idiomas, el Manager selecciona automáticamente la que coincide con el idioma actual de la aplicación (con respaldo al idioma base o inglés).
- El origen predeterminado es [OneUI Mods](https://github.com/OneUI-Mods). Para cambiarlo, abre **Ajustes**, introduce la URL de la API de GitHub Releases en **URL de GitHub Releases** y toca **Guardar**.
- Antes de instalar cualquier APK (descargado o seleccionado localmente), el Manager verifica el nombre del paquete y el certificado de firma.

## Idiomas compatibles

La aplicación es compatible con los siguientes 10 idiomas:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

En Android 13 y versiones posteriores, puedes elegir un idioma específico para el Manager en **Ajustes → Aplicaciones → Idiomas de las aplicaciones** (`android:localeConfig`).

## Diseño y licencias

- **Material You (Color dinámico)** adapta los colores de la interfaz Material 3 a tu fondo de pantalla. En dispositivos compatibles con Android 12 o posterior se puede activar o desactivar desde **Ajustes**; cuando está desactivado o no es compatible, se utiliza el tema azul estándar.
- En **Ajustes**, toca **Licencias de código abierto** para consultar en una vista unificada a pantalla completa las licencias del Manager y sus bibliotecas, con búsqueda, lectura/copia del texto completo y compatibilidad con tamaños de fuente grandes.

## Notas importantes

- El Manager no cambia directamente el sonido del obturador de la cámara. Que la app principal pueda modificar ese ajuste depende del dispositivo y de la versión de la aplicación Cámara.
- Las pruebas en dispositivos físicos cubren hasta Android 16 / One UI 8.5. Android 17 aún no está verificado.
- Si Shizuku se ha detenido, reinícialo antes de usar el Manager.
- Galaxy Shutter Mute Manager no es una aplicación oficial de Samsung.

## Informes de errores y desarrollo

Informa de errores en [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues) indicando el modelo del dispositivo, versión del sistema operativo, versiones del Manager y Galaxy Shutter Mute y los pasos para reproducirlo.

Para mantener reducido el tamaño del APK de lanzamiento, la compilación aplica reducción de código y recursos con R8, incluye solo la ABI `arm64-v8a` y conserva únicamente los recursos de los 10 idiomas compatibles.

[Guía para desarrolladores (japonés)](development.md) · [Entorno de compilación](build-environment.md) · [LICENSE](../LICENSE)

## Apoya el desarrollo

Si este proyecto te resulta útil, puedes apoyar mi trabajo a través de [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Apoya el desarrollo](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
