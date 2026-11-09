# Registro de pruebas — T10 BreakU

## 1. Objetivo

Verificar el funcionamiento de BreakU mediante pruebas manuales y automatizadas, documentando los resultados y las incidencias encontradas.

## 2. Entorno de pruebas

- Aplicación: BreakU
- Plataforma: Android
- Dispositivo: Emulador Pixel 8
- Variante: devDebug
- Proyecto Firebase: breaku-ucb

## 3. Pruebas automatizadas

Comando: `.\gradlew :shared:testAndroidHostTest`

**Resultados verificados:**
- Pruebas ejecutadas: 57
- Pruebas aprobadas: 57
- Pruebas fallidas: 0
- Resultado: BUILD SUCCESSFUL

Las pruebas de iOS no se ejecutaron desde Windows.

## 4. Pruebas manuales

| ID | Funcionalidad | Qué se comprobará | Estado    |
|---|---|---|-----------|
| P01 | Login | Iniciar sesión con credenciales válidas | Aprobada  |
| P02 | Sesión | Conservar la sesión después de cerrar la app | Aprobada  |
| P03 | Logout | Volver a Login al cerrar sesión | Aprobada  |
| P04 | Temas | Cambiar entre Sistema, Claro, Oscuro y Alto contraste | Aprobada  |
| P05 | Diseño | Verificar legibilidad de las pantallas | Aprobada  |
| P06 | Push | Comprobar registro del token en Firebase | Aprobada  |
| P07 | Push | Comprobar eliminación del token al cerrar sesión | Aprobada  |
| P08 | Push | Recibir notificaciones en primer y segundo plano | Bloqueada |
| P09 | Firestore | Mostrar sugerencias, lugares, eventos y actividades | Aprobada  |
| P10 | Room | Mostrar información local sin internet | Aprobada  |
| P11 | Sincronización | Sincronizar cambios al recuperar internet | Pendiente |
| P12 | Social | Actualizar participantes entre dos dispositivos | Pendiente |
| P13 | Social | Unirse y salir de una actividad | Parcial   |
| P14 | Navegación | Recorrer pantallas sin cierres inesperados | Aprobada  |

Estados posibles: **Pendiente, Aprobada, Fallida o Bloqueada**.

## 5. Seguridad de Firebase

Se verificó que Firestore y Realtime Database utilizan temporalmente reglas públicas de lectura y escritura durante el desarrollo.

Estas reglas no tienen una fecha de vencimiento explícita, pero requieren restricciones antes de utilizar datos reales o publicar la aplicación.

No se realizaron modificaciones en la configuración.

## 6. Incidencias

P08 — Bloqueada: No se pudo ejecutar la prueba de notificaciones push porque no están configuradas las credenciales de Firebase Admin SDK necesarias para iniciar el backend. Pendiente de coordinación con el equipo.
P11 — Incidencia en investigación: después de recuperar internet, la aplicación funciona y muestra actividades en Social. Sin embargo, «Tutorías de física» sigue existiendo en Firestore y no aparece en la aplicación, incluso después de revisar filtros y reiniciarla. Pendiente de identificar la causa.
P13 — Resultado parcial: Se verificó correctamente la acción «Unirse» en la actividad «Tutorías de física». El botón cambió a «Unido» y la participación apareció en Firebase Realtime Database. No se encontró una opción visible para abandonar la actividad.## 7. Conclusión

## 7. Conclusión

Se realizaron 14 comprobaciones manuales de BreakU en un emulador Pixel 8, además de ejecutar las pruebas automatizadas del módulo compartido.

**Resultados manuales:**
- 10 pruebas aprobadas.
- 2 pruebas parciales: P11 y P13.
- 1 prueba pendiente: P12.
- 1 prueba bloqueada: P08.

**Pruebas automatizadas:** 57 aprobadas y 0 fallidas mediante `:shared:testAndroidHostTest`.

Se verificó satisfactoriamente el inicio y cierre de sesión, la persistencia de sesión, los temas visuales, la legibilidad, el registro y eliminación de tokens, la visualización de datos, la disponibilidad de contenido sin internet y la navegación.

**Aspectos pendientes:**

- **P08:** configurar de forma segura las credenciales del backend para enviar y recibir notificaciones push.
- **P11:** verificar un cambio nuevo sincronizado entre Room y Firestore después de recuperar internet. La reconexión y visualización de datos sí funcionaron.
- **P12:** comprobar la actualización de participantes utilizando dos dispositivos simultáneamente.
- **P13:** la acción de unirse funciona y se refleja en Firebase; no se encontró una opción visible para abandonar una actividad.

Se revisaron las reglas de seguridad de Firestore y Realtime Database, identificando permisos públicos temporales de desarrollo que requieren restricciones antes de una publicación con datos reales.

Las pruebas de compilación y ejecución específicas de iOS quedaron pendientes por no disponer de macOS y Xcode.

El estado de calidad documentado corresponde a las funcionalidades probadas en el entorno Android indicado y no constituye una validación completa para producción.

