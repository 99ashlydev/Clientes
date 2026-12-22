# Clientes 

Aplicación Android para administración de un negocio de uñas (gel y acrílicas). Uso individual para la manicurista. 100% offline.

## Módulos incluidos

- **Inicio (Dashboard)**: resumen del día (citas de hoy, ingresos del mes, ganancia neta, rellenos pendientes, deudas)
- **Agenda**: calendario mensual, vista del día, citas (crear/editar/eliminar), detección de solapamientos, lista de espera
- **Clientes**: CRM completo (ficha, historial, etiquetas, búsqueda, filtros, clientas inactivas, deudas)
- **Servicios**: catálogo con precio base, duración, variantes, combos, promociones, recargos
- **Caja**: cobro con cálculo en tiempo real, métodos de pago, propina, deudas, recibo compartible por WhatsApp, cierre de caja
- **Rellenos**: próximos, esta semana, atrasados, recordatorio por WhatsApp con plantilla editable
- **Finanzas**: ingresos por día/semana/mes/año, gastos, ganancia neta, servicios más rentables, clientas que más gastan
- **Inventario**: materiales con stock, alerta de stock bajo, lista de compras sugerida
- **Ajustes**: moneda (USD/CUP), nombre del negocio, días de relleno por defecto, plantilla WhatsApp, permiso de notificaciones
- **Notificaciones locales**: recordatorio 24h antes de cada cita + alerta diaria de rellenos (WorkManager)

## Stack

- Kotlin + Jetpack Compose + Material 3
- Room + Hilt + Navigation Compose + WorkManager + DataStore
- minSdk 29 (Android 10) / targetSdk 34 (Android 14)
- Gradle 8.7 / AGP 8.5.2 / Kotlin 2.0.20

## Compilar

Cada push a `main` compila el APK debug en GitHub Actions y lo sube como artifact `clientes-debug-apk`.

Para compilar localmente (necesitas Gradle 8.7+):
```bash
gradle assembleDebug