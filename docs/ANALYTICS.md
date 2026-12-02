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

Se verificaron los seis tipos de eventos mediante Logcat.

La compilación del APK y la ejecución de las pruebas unitarias de Mood finalizaron con BUILD SUCCESSFUL.

También se comprobó el envío de eventos al servidor de Analytics mediante una respuesta HTTP 204.

## Evidencia de DebugView

Pendiente de incorporar la captura conjunta de cinco eventos distintos.

## Privacidad

Los parámetros de los eventos no incluyen nombres, correos electrónicos ni contraseñas.

## Alcance

La verificación se realizó en Android. La ejecución de pruebas del simulador iOS requiere macOS.

La finalización automática del temporizador no fue verificada durante esta sesión.