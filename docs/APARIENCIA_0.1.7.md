# PULSO 0.1.7 — Apariencia (punto 32)

## Alcance auditado
- Configuración > Apariencia es el único lugar para cambiar el modo visual.
- Modos: Automático (según el sistema), Día y Noche.
- Paletas independientes: PULSO y TALDEV.
- Selección persistente en preferencias locales y aplicación inmediata.
- Valor inicial: Automático + PULSO.
- La elección de paleta no altera la elección de modo, y viceversa.
- Las pantallas consumen colores semánticos centralizados en Appearance.
- No se detectaron controles de Día/Noche fuera de Apariencia en MainActivity.
- Los colores semánticos de error y éxito se conservan; no sustituirlos por colores de marca cuando cumplen una función de estado.

## Validación pendiente al cierre de versión
- Confirmar en emulador las cuatro combinaciones: PULSO Día/Noche y TALDEV Día/Noche.
- Confirmar persistencia tras reinicio y comportamiento Automático al cambiar el modo del sistema.
- Revisar contraste y ausencia de controles de tema en el resto de la aplicación.
- No se ejecutan pruebas en emulador en este punto por decisión de consolidarlas después del punto 35.

## Decisión
No duplicar ni reimplementar la configuración existente. Cierre de implementación sujeto a CI y validación visual final.
