# PULSO 0.1.7 — Accesibilidad y módulos futuros con IA

## 34. Accesibilidad
Alcance: revisión inicial de la aplicación terminada; validación visual y funcional consolidada después del punto 35.

Implementado en esta revisión:
- Encabezados de pantalla identificables como encabezados de accesibilidad desde API 28; texto legible en versiones anteriores.
- Navegación principal con foco y anuncio de pestaña seleccionada.
- Áreas táctiles mínimas de 48 dp en iconos informativos.
- Botones y campos principales con altura flexible para facilitar ampliación de texto.

Validación pendiente en dispositivo/emulador:
1. TalkBack: recorrido lógico, etiquetas de campos, acciones y diálogos.
2. Escalado de fuente 130% y 200%, sin recortes ni solapamientos.
3. Contraste en PULSO/TALDEV y modos día/noche.
4. Navegación por teclado y foco visible.
5. Revisión de gráficos y estados financieros sin dependencia exclusiva del color.

No se declara conformidad WCAG ni se considera sustituida la revisión humana. El mínimo Android es API 26; probar también esa versión cuando sea posible.

## 35. IA — propuesta futura (sin implementar)
Priorizar IA como capa opcional de asistencia, no como motor de cálculo ni fuente de verdad financiera.

- Fase 1: clasificación sugerida de movimientos y explicación en lenguaje natural de indicadores calculados localmente.
- Fase 2: detección de anomalías y sugerencias de hábitos basadas en reglas verificables.
- Fase 3: asistente conversacional contextual, solo con consentimiento granular y datos mínimos.
- Arquitectura: datos financieros y cálculos en el dispositivo; servicio intermedio TALDEV autenticado si se usa un modelo externo; nunca incrustar claves en Android.
- Privacidad: no transmitir datos por defecto; mostrar qué se comparte, minimizar y anonimizar cuando sea viable; permitir revocación y eliminación según política aplicable.
- Control: sugerencias revisables por el usuario; nunca ejecutar pagos, modificar saldos ni borrar movimientos automáticamente.
- Calidad: registrar versión del modelo y reglas, evaluar precisión, errores y sesgos con datos sintéticos; informar limitaciones.
- Dependencia: arquitectura de privacidad, identidad y autenticación de versiones posteriores antes de cualquier envío externo.

Decisión de alcance: no se añade SDK, modelo ni envío de datos en 0.1.7. La IA es una hoja de ruta sujeta a validación de privacidad, costo y seguridad.
