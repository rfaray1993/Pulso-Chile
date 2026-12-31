# PULSO 0.1.7-alpha — Seguridad y continuidad

## Alcance verificado en código

### Datos financieros locales
- Claves protegidas: `movements`, `account_catalog` y `categories`.
- AES-GCM autenticado, nonce aleatorio y clave AES en Android Keystore.
- El nombre de cada preferencia se incorpora como dato autenticado para impedir intercambio de valores.
- Migración de valores anteriores en texto plano: se prepara el cifrado completo y se confirma en una sola escritura de preferencias.
- Si la migración o el descifrado falla, la app no sustituye los datos por arreglos vacíos ni permite continuar como si la apertura hubiera sido correcta.
- Preferencias generales no financieras permanecen fuera de este cifrado.
- `allowBackup=false` evita que el respaldo automático del sistema se presente como mecanismo de recuperación de PULSO.

### Bloqueo de acceso
- Activación y desactivación requieren autenticación del dispositivo.
- Android 11+ (API 30+): biometría fuerte o credencial del dispositivo.
- Android 8–10: confirmación de credencial del dispositivo.
- El PIN, patrón o contraseña es el del dispositivo; PULSO no almacena ni verifica un PIN propio.
- Con bloqueo activo se utiliza `FLAG_SECURE` y se vuelve a bloquear al salir de la actividad.
- Si no existe bloqueo seguro del dispositivo, no se habilita el bloqueo de PULSO.

### Respaldos locales
- Directorio privado de la app; clave independiente en Android Keystore.
- AES-GCM con nonce aleatorio y escritura atómica.
- Máximo: 3 automáticos y 1 manual.
- Los automáticos se generan tras cambios financieros, con breve consolidación de escrituras.
- El manual reemplaza únicamente el manual anterior.
- La rotación automática conserva los tres más recientes; el manual no participa en esa rotación.
- Los respaldos locales son dependientes de la instalación y no sustituyen al respaldo portátil.
- La restauración valida el contenido y requiere confirmación y autenticación del dispositivo antes de reemplazar datos.

### Respaldo externo portátil
- Formato `.pulso` cifrado con AES-GCM.
- Derivación de clave: PBKDF2-HMAC-SHA256, 310.000 iteraciones, salt aleatorio.
- Contraseña independiente de al menos 12 caracteres; PULSO no puede recuperarla.
- El selector Android permite guardar o abrir archivos en ubicaciones y proveedores disponibles en el dispositivo.
- Un archivo externo incompleto debe eliminarse manualmente si el proveedor no completa la escritura.

### Restablecimiento — punto 26
- Restablecer datos financieros: elimina movimientos, confirmaciones, cuentas y categorías personalizadas; conserva preferencias generales y respaldos locales salvo selección expresa.
- Eliminar solo respaldos locales: conserva datos financieros actuales.
- Restablecer ambos: confirma primero los datos y luego elimina los respaldos locales. Si la segunda operación falla, se informa el resultado parcial.
- Ninguna operación borra archivos externos.

## Límites y dependencias pendientes

- Sin inicio de sesión Google, Apple, Microsoft u otro proveedor.
- Sin API propia de Google Drive, OneDrive, MEGA o iCloud; el acceso externo depende del selector Android y de los proveedores instalados.
- Sin sincronización multidispositivo ni recuperación de claves locales tras reinstalación.
- Sin PIN independiente de PULSO.
- Sin pruebas instrumentadas en dispositivos físicos o emuladores con biometría/credencial real registradas en este documento.
- Integraciones remotas, identidad federada, recuperación de cuenta y continuidad multidispositivo requieren diseño, credenciales, consentimiento y pruebas específicas en la fase posterior de seguridad.

## Verificación requerida antes de cierre funcional

1. Actualizar una instalación con datos existentes y verificar migración sin pérdida.
2. Confirmar que los tres valores financieros persistidos no quedan en texto plano.
3. Activar/desactivar bloqueo; probar huella/rostro compatible, PIN y retorno desde selector externo.
4. Crear cuatro automáticos y dos manuales; verificar límite 3+1 y orden.
5. Restaurar respaldo válido; rechazar contraseña incorrecta, archivo alterado y formato incompatible.
6. Probar los tres escenarios de restablecimiento y verificar que los archivos externos sobreviven.
7. Verificar comportamiento tras reinstalación: solo el respaldo portátil con contraseña debe utilizarse como mecanismo de recuperación.
8. Confirmar APK release firmado y pruebas unitarias exitosas en GitHub Actions.

El cierre técnico local no equivale a validación operativa en dispositivos ni a la entrega de integraciones cloud.
