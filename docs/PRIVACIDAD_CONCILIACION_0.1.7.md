# PULSO 0.1.7 — Privacidad y conciliación

## Punto 29
- Política y procedimiento genéricos versión 1.0 en PrivacyNotice.
- Aceptación afirmativa al abrir la aplicación; registro local de versión y fecha.
- Documentos consultables desde Configuración > Información de PULSO.
- La aceptación local no constituye constancia central ni prueba de envío por correo.
- Pendiente: identidad verificada, correo registrado, servicio de entrega, reintentos y constancias dirigidas al usuario y a Taldev. No incorporar credenciales en el APK.
- Revisión jurídica requerida antes de publicación. Ley chilena 19.628 y modificación 21.719; verificar texto consolidado y obligaciones vigentes aplicables al lanzamiento.

## Punto 30
- Fixture sintético de pruebas: controlled-financial-snapshot.json. No contiene información real.
- Banco de prueba: ingreso 1.500.000, egreso 400.000, traslado 200.000 hacia Ahorro de prueba.
- Resultado esperado: banco 900.000, ahorro 200.000, consolidado 1.100.000; el traslado no modifica el consolidado.
- Categorías, subcategorías y segundo nivel incluidos. Cuentas y subcuentas sintéticas incluidas.
- Pruebas unitarias de conciliación y recurrencia añadidas.
- La fixture es exclusivamente de testeo; no se carga automáticamente sobre datos financieros reales.
- Pendiente: definir e implementar flujo de entrenamiento seguro y reversible, sin sobrescribir información existente.
- Prueba integral definitiva después de completar todos los cambios de la versión y antes de declarar el punto cerrado.

## Criterios de cierre
1. CI verde y APK firmado.
2. Documentos revisados y accesibles.
3. Entrega verificable de constancias a ambos destinatarios.
4. Datos de entrenamiento disponibles mediante flujo explícito y seguro.
5. Conciliación integral final con evidencia de resultados.
