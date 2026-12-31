# PULSO 0.1.7 — Intercambio de información y continuidad web

## Alcance del punto 28
Android mantiene la exportación e importación portátil cifrada ya disponible mediante el selector de archivos. Esta entrega versiona el contrato del contenido financiero y documenta los límites de la futura integración web. No crea una API remota, cuenta de usuario ni sincronización automática.

## Formato portable
- Archivo .pulso, contenido financiero JSON codificado en UTF-8, dentro del contenedor cifrado existente.
- Esquema financiero: 1; contrato de intercambio: 1; identificador: pulso-financial-snapshot.
- Metadatos internos: interchange.format, interchange.version, interchange.encoding e interchange.importMode.
- Secciones: movements, accounts y categories, con sus estructuras existentes.
- Los archivos anteriores sin metadatos siguen siendo compatibles con el esquema 1.
- Metadatos presentes pero incompatibles se rechazan antes de reemplazar datos.
- El cifrado existente es AES-GCM con derivación PBKDF2-HMAC-SHA256 y contraseña independiente. La contraseña no se recupera desde la app.
- El archivo se trata como una instantánea completa. La importación sustituye los datos financieros tras validación; no fusiona registros.
- Los datos financieros cifrados en el dispositivo se descifran para construir la instantánea y se vuelven a cifrar al persistir tras importación.

## Flujo Android
1. Exportar desde Configuración > Seguridad y respaldo, con contraseña independiente.
2. Guardar en una ubicación elegida mediante el selector de archivos.
3. Importar el archivo seleccionado y proporcionar su contraseña.
4. Validar cifrado, esquema, secciones y contenido antes de confirmar reemplazo.
5. Confirmar la restauración con la autenticación de dispositivo ya implementada.
6. Si el archivo es inválido o incompatible, conservar los datos existentes.

## Arquitectura futura Android/Web
- Mantener el contrato de intercambio independiente de la interfaz.
- La versión web deberá implementar el mismo esquema y reglas de validación.
- El formato actual de respaldo es portable, no equivale a una API de sincronización.
- Diseñar por separado identidad, autorización, consentimiento, API versionada y almacenamiento remoto.
- Para sincronización real, definir identificadores persistentes, revisiones, borrados propagables, cursores, idempotencia y resolución de conflictos antes de habilitarla.
- No inferir que el último archivo importado es el más reciente; un reemplazo puede sobrescribir cambios locales.
- Definir estrategia de claves portables, recuperación y cifrado extremo a extremo antes de enviar datos financieros a un servicio remoto.
- No almacenar contraseñas de exportación ni claves de descifrado en el servidor sin un diseño de seguridad explícito.
- La futura sincronización requiere pruebas de conflictos, desconexión, reintentos, revocación y restauración.

## Fuera del alcance de 0.1.7
- Inicio de sesión remoto y autorización de proveedores.
- Sincronización Android/Web o entre dispositivos.
- Importación bancaria, CSV/XLSX, mapeo de columnas o conciliación externa.
- API pública o privada de PULSO.
- Validación física en Android, diferida al cierre de los 35 puntos.

## Criterios técnicos
- Compilación release y pruebas unitarias exitosas.
- Pruebas del contrato: versión, formato, codificación y modo de importación.
- Los respaldos anteriores siguen siendo aceptados por la ruta existente sin metadatos.
- No se presenta la exportación como sincronización automática.
