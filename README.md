# PULSO Chile

El ritmo de tus finanzas.

Aplicación Android nativa de finanzas personales. Versión verificable: **0.1.7-alpha**, código 10, Android 8+ (API 26).

## Estado
- Movimientos, cuentas, categorías, proyección y recordatorios locales.
- Cifrado autenticado de los datos financieros locales mediante Android Keystore.
- Bloqueo opcional con biometría fuerte o PIN/patrón/contraseña del dispositivo.
- Respaldos locales cifrados: hasta 3 automáticos y 1 manual.
- Exportación e importación de respaldo portátil cifrado con contraseña independiente.
- Restauración protegida por autenticación del dispositivo.
- Restablecimiento independiente de datos financieros y respaldos locales.
- Sin sincronización ni inicio de sesión remoto implementados.

## Compilación
GitHub Actions ejecuta pruebas unitarias, compila el APK release, verifica metadatos y firma, y publica el artefacto `Pulso-0.1.7-alpha`.

Abrir **Actions → Android APK → ejecución exitosa → Artifacts**.

## Seguridad y alcance
- El PIN utilizado es el del dispositivo; no existe un PIN propio de PULSO.
- Los respaldos locales dependen de la clave del dispositivo y no son portátiles.
- El respaldo externo usa contraseña independiente; PULSO no puede recuperarla.
- La eliminación local no borra archivos externos seleccionados por el usuario.
- Google Drive, OneDrive, MEGA u otros proveedores pueden ofrecerse mediante el selector de archivos Android si están disponibles; no existe integración directa ni autenticación federada propia.
- Esta versión sigue siendo alpha. Validar migración, restauración y bloqueo en dispositivos reales antes de utilizar información financiera crítica.

Detalle: [Seguridad y continuidad 0.1.7](docs/SEGURIDAD_0.1.7.md).
