# PULSO 0.1.7 — Privacidad y conciliación

## Punto 29
- Política y procedimiento genéricos versión 1.0 en PrivacyNotice.
- Aceptación afirmativa al abrir la aplicación; registro local de versión y fecha.
- Documentos consultables desde Configuración > Información de PULSO.
- La aceptación local no constituye constancia central ni prueba de envío por correo.
- Fuera del alcance 0.1.7: identidad verificada, correo registrado, entrega de constancias y trazabilidad centralizada; sujetos a planificación futura. No incorporar credenciales en el APK.
- Revisión jurídica requerida antes de publicación. Ley chilena 19.628 y modificación 21.719; verificar texto consolidado y obligaciones vigentes aplicables al lanzamiento.

## Punto 30
- Fixture sintético de pruebas: controlled-financial-snapshot.json. No contiene información real.
- Banco de prueba: ingreso 1.500.000, egreso 400.000, traslado 200.000 hacia Ahorro de prueba.
- Resultado esperado: banco 900.000, ahorro 200.000, consolidado 1.100.000; el traslado no modifica el consolidado.
- Categorías, subcategorías y segundo nivel incluidos. Cuentas y subcuentas sintéticas incluidas.
- Pruebas unitarias de conciliación y recurrencia añadidas.
- La instalación nueva, tras aceptar privacidad por primera vez, prepara y valida datos sintéticos de entrenamiento por defecto.
- La carga se omite si ya existe cualquiera de las tres claves financieras (movimientos, cuentas o categorías), incluso si está vacía; no se sobrescriben datos existentes.
- Los tres catálogos se guardan juntos mediante el almacenamiento financiero cifrado; la marca local evita una segunda carga.
- Los ejemplos se identifican en Inicio y pueden eliminarse mediante Configuración > Almacenamiento > Restablecer datos financieros. El restablecimiento no reactiva la carga.
- Los saldos iniciales sintéticos son cero; las confirmaciones y conciliación integral se validarán al cierre de la versión.
- Prueba integral definitiva después de completar todos los cambios de la versión y antes de declarar el punto cerrado.

## Criterios de cierre
1. CI verde y APK firmado o firma de desarrollo identificada para pruebas; evidencia de ejecución.
2. Documentos revisados jurídicamente y accesibles; validar identidad del responsable antes de publicación.
3. Aceptación local verificable en pruebas de instalación limpia, reinicio y cambio de versión; sin exigir constancias remotas en 0.1.7.
4. Datos de entrenamiento disponibles por defecto únicamente en instalación nueva, identificados y sin sobrescribir información existente.
5. Conciliación integral final con evidencia de resultados.
