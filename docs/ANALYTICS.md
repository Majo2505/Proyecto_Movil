# Firebase Analytics — BreakU

## Objetivo

Registrar las interacciones de los usuarios con las principales funcionalidades de BreakU mediante Firebase Analytics.

## Implementación

Se utiliza la interfaz AnalyticsTracker para desacoplar los ViewModels del SDK de Firebase.

FirebaseAnalyticsTracker permite registrar eventos mediante una implementación multiplataforma con expect/actual.

La dependencia se proporciona mediante Koin y las llamadas se realizan desde los ViewModels.

FakeAnalyticsTracker permite verificar los eventos mediante pruebas unitarias sin depender de Firebase.

## Eventos implementados

| Evento | Pantalla | Cuándo se dispara | Parámetro |
|---|---|---|---|
| screen_view | Inicio, Mood, Sugerencias, Temporizador y Perfil | Al inicializar el ViewModel | screen_name |
| mood_selected | Mood | Al seleccionar un estado de ánimo | mood |
| suggestion_started | Sugerencias | Al presionar Start | category |
| timer_completed | Temporizador | Al llegar a cero o presionar Terminar ahora | category |
| theme_changed | Perfil | Al cambiar el tema | mode |
| logout | Perfil | Al cerrar sesión | Ninguno |
| login_success | Login | Al iniciar sesión con éxito | method |
| activity_joined | Social | Al unirse con éxito a una actividad | activity_id, category |
| activity_created | Social | Al crear una actividad con éxito | category, minutes |
| event_opened | Detalle de evento | Al abrir un evento | event_id |

## Verificación en Android

Aplicación: ucb.edu.bo.dev

Dispositivo: emulador Android.

Activación de DebugView:

```bash
adb shell setprop debug.firebase.analytics.app ucb.edu.bo.dev
```

## Resultados

| Evento | Resultado en Logcat |
|---|---|
| screen_view | Correcto |
| mood_selected | Correcto - CANSADO |
| suggestion_started | Correcto - RELAX |
| timer_completed | Correcto - RELAX, finalización manual |
| theme_changed | Correcto - LIGHT y DARK |
| logout | Correcto |
| login_success | Correcto - method=email |
| activity_joined | Correcto - activity_id=1, category=ESTUDIO |
| activity_created | Correcto - category=RELAX, minutes=20 |

Se verificaron nueve tipos de eventos mediante Logcat.

login_success, activity_joined y activity_created se comprobaron el 5 de diciembre de 2026 en el emulador Pixel 9, con la etiqueta FA-SVC de Logcat. No se verificaron en DebugView.

La compilación del APK y la ejecución de las pruebas unitarias de Mood finalizaron con BUILD SUCCESSFUL.

También se comprobó el envío de eventos al servidor de Analytics mediante una respuesta HTTP 204.

## Evidencia de DebugView

Verificacion realizada el 2 de diciembre de 2026 en el emulador Pixel 6.

Se confirmaron los siguientes seis tipos de eventos en Firebase DebugView:

| Evento | Resultado |
|---|---|
| screen_view | Correcto |
| mood_selected | Correcto |
| suggestion_started | Correcto |
| timer_completed | Correcto |
| theme_changed | Correcto |
| logout | Correcto |

Los seis tipos de eventos se encuentran registrados en las capturas de evidencia.

### Evidencia 1

![Eventos de Analytics](evidence/analytics/debugview-eventos-01.png)

### Evidencia 2

![Eventos de cambio de tema y cierre de sesion](evidence/analytics/debugview-eventos-02.png)

## Privacidad

Los parámetros de los eventos no incluyen nombres, correos electrónicos ni contraseñas.

## Alcance

La verificación se realizó en Android. La ejecución de pruebas del simulador iOS requiere macOS.

La finalización automática del temporizador no fue verificada durante esta sesión.