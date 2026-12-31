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
- La fixture es exclusivamente de testeo; no se carga automáticamente sobre datos financieros reales.
- Pendiente: definir e implementar flujo de entrenamiento seguro y reversible, sin sobrescribir información existente.
- Prueba integral definitiva después de completar todos los cambios de la versión y antes de declarar el punto cerrado.

## Criterios de cierre
1. CI verde y APK firmado o firma de desarrollo identificada para pruebas; evidencia de ejecución.
2. Documentos revisados jurídicamente y accesibles; validar identidad del responsable antes de publicación.
3. Aceptación local verificable en pruebas de instalación limpia, reinicio y cambio de versión; sin exigir constancias remotas en 0.1.7.
4. Datos de entrenamiento disponibles mediante flujo explícito y seguro.
5. Conciliación integral final con evidencia de resultados.
