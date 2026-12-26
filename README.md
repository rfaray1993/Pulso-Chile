# PULSO Chile

El ritmo de tus finanzas.

Aplicación Android nativa, creada desde cero. Versión 0.1.0-alpha: movimientos de ingreso/egreso y proyección de 36 meses. Los datos de prueba se guardan localmente en el dispositivo.

## Compilación
GitHub Actions ejecuta pruebas unitarias y genera el APK debug en el artefacto `PULSO-0.1.0-alpha-debug`. Abrir Actions > Android APK > ejecución exitosa > Artifacts. Descomprimir el ZIP e instalar app-debug.apk en Android 8 o superior.

## Alcance de prueba
- Cuenta unificada, CLP, 36 meses desde el mes actual.
- Movimientos únicos, recurrentes y variables; categorías recuperadas del modelo financiero y completadas con registros históricos.
- Tratamiento y destino 2 son etiquetas; no crean transferencias ni subcuentas contables. Ahorro/provisión/inversión se suma según ingreso o egreso declarado.
- No introducir datos financieros reales: esta alfa no incluye PIN, biometría ni cifrado de datos financieros específico.
