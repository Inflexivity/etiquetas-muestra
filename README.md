# Etiquetas de muestra

App Android para imprimir etiquetas de muestras de laboratorio en una **Brother QL-1110NWB por Bluetooth**. Hecha para el proyecto de impresiones de mascrap.

El analista captura folio, tipo de muestra, origen y analista; ve la etiqueta exacta antes de imprimir; imprime una o varias copias; y puede reimprimir cualquier etiqueta desde el historial.

## Funciones

- **Folio automático** `M-AAAA-00001`, que avanza solo después de cada impresión y se reinicia cada año. También se puede escribir uno a mano.
- **Vista previa real:** la misma imagen de 300 dpi que se manda a la impresora.
- **Copias** de 1 a 50 en un solo trabajo.
- **Historial** local con reimpresión y borrado.
- **Configuración:** elegir la impresora emparejada, el tamaño de etiqueta (DK-11204, DK-11201, DK-11209, DK-11202) e imprimir una prueba.
- Errores claros: Bluetooth apagado, falta de permiso, impresora apagada o sin emparejar, error que reporta la impresora.

## Tecnologías

| Capa | Qué usa |
| --- | --- |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Presentación | MVVM con `ViewModel` + `StateFlow` |
| Datos | Room (historial), DataStore (configuración) |
| Inyección de dependencias | Hilt |
| Impresión | Brother Print SDK v4 (`com.brother.sdk.lmprinter`) por Bluetooth clásico |
| Concurrencia | Coroutines; `Mutex` para no abrir dos trabajos a la vez |
| Tests | JUnit, kotlinx-coroutines-test, repositorios e impresora falsos |

## Arquitectura

```
ui/            Pantallas Compose + ViewModels (Nueva, Historial, Configuración)
domain/        Modelos, interfaces (EtiquetaRepository, ImpresoraEtiquetas…) y GeneradorFolio
data/          Room y DataStore (implementan las interfaces de domain)
impresion/     RenderizadorEtiqueta (dibuja la imagen) y BrotherQlImpresora (único lugar que usa el SDK)
di/            Módulos de Hilt
```

Los ViewModels solo conocen la interfaz `ImpresoraEtiquetas`. Por eso se prueban sin impresora (`ImpresoraFalsa` en los tests), y cambiar de marca de impresora solo implica escribir otra implementación.

## Cómo compilar

1. **Descarga el SDK de Brother.** Por su licencia no se incluye en el repositorio. Bájalo del [Brother Developer Center](https://support.brother.com/g/s/es/dev/en/mobilesdk/android/index.html) (Brother Print SDK for Android, versión 4) y copia `BrotherPrintLibrary.aar` en `app/libs/`.
2. Abre la carpeta en Android Studio (Ladybug o más nuevo, JDK 17) y deja que sincronice Gradle.
3. Ejecuta las pruebas: `./gradlew test`.
4. Instala en un teléfono con Bluetooth: `./gradlew installDebug`.

## Cómo usarla

1. Enciende la QL-1110NWB y emparéjala desde **Ajustes > Bluetooth** del teléfono.
2. En la app, ve a **Configuración**, da el permiso de Bluetooth, elige la impresora y el tamaño de etiqueta.
3. Imprime una **etiqueta de prueba**.
4. En **Nueva**, llena los datos y toca **Imprimir**.

> Si el texto sale atravesado con tu rollo, cambia `Rotate90` por `Rotate270` en `BrotherQlImpresora.kt`.

## Pendientes y siguientes pasos

- Agregar código QR o de barras con el folio.
- Sincronizar el historial con el servidor (MSC_PROD) mediante una API.
- Pruebas instrumentadas de las pantallas con Compose UI Test.

## Historia

Empezó como una prueba rápida basada en el ejemplo del SDK de Brother: un solo botón, la MAC escrita en el código y un `Thread` sin manejo de errores. Esta versión la reescribe con arquitectura por capas, captura de datos, historial, configuración y pruebas.
