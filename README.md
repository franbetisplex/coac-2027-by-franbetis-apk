# COAC 2027 - By Franbetis

App Android que muestra https://carnavaldecadiz2027.base44.app/ a pantalla completa.

- Paquete: `com.coac2027byfranbetis`
- Versión: `1.0` (código 1)
- Formato: móvil / tableta
- Color de fondo: `#0B0F0C`

## Compilar la APK

1. Sube esta carpeta al repositorio.
2. En GitHub abre la pestaña **Actions** y espera a que termine *Compilar APK*.
3. Descarga la APK desde **Artifacts**.

## Cambiar la web

Edita `START_URL` en `app/src/main/java/com/coac2027byfranbetis/MainActivity.java`.

## Firma

La APK final se firma automáticamente. Para usar tu propio keystore, añade los secretos
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD` al repositorio.
