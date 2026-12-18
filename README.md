# Etiquetas de muestra

App Android para imprimir etiquetas de muestras de laboratorio en una **Brother QL-1110NWB por Bluetooth**. Hecha para el área de impresiones del proyecto mascrap.

El analista captura folio, tipo de muestra, origen y analista; ve la etiqueta exacta antes de imprimir; imprime una o varias copias; reimprime desde el historial y exporta todo a CSV.

![Ejemplo de etiqueta de 17 × 54 mm](docs/etiqueta-ejemplo.png)

*Diseño de una etiqueta DK-11204 (17 × 54 mm) con QR. La imagen real la genera la app a 300 dpi.*

## Funciones

- **Folio automático** `M-AAAA-00001`, que avanza después de cada impresión y se reinicia cada año. También se puede escribir uno a mano.
- **Código QR** con el folio, para escanear la muestra con la cámara o un lector. Se puede apagar en Configuración.
- **Vista previa real:** la misma imagen que se manda a la impresora.
- **Copias** de 1 a 50 en un solo trabajo.
- **Historial** local con reimpresión y borrado.
- **Exportar a CSV** para cargar las muestras en el sistema de análisis o abrirlas en Excel (UTF-8 con BOM, fechas `AAAA-MM-DD HH:MM`).
- **Configuración:** impresora emparejada, tamaño de etiqueta (DK-11204, DK-11201, DK-11209, DK-11202) e impresión de prueba.
- Errores claros: Bluetooth apagado, falta de permiso, impresora apagada o sin emparejar, error que reporta la impresora.

## Tecnologías

| Capa | Qué usa |
| --- | --- |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Presentación | MVVM con `ViewModel` + `StateFlow` |
| Datos | Room (historial), DataStore (configuración) |
| Inyección de dependencias | Hilt |
| Impresión | Brother Print SDK v4 (`com.brother.sdk.lmprinter`) por Bluetooth clásico |
| QR | ZXing |
| Concurrencia | Coroutines; `Mutex` para no abrir dos trabajos a la vez |
| Pruebas | JUnit y kotlinx-coroutines-test (unitarias); Compose UI Test (interfaz) |

## Arquitectura

```
ui/            Pantallas Compose + ViewModels (Nueva, Historial, Configuración)
domain/        Modelos, interfaces (EtiquetaRepository, ImpresoraEtiquetas…), GeneradorFolio y ExportadorCsv
data/          Room y DataStore (implementan las interfaces de domain)
impresion/     RenderizadorEtiqueta (dibuja la imagen y el QR) y BrotherQlImpresora (único lugar que usa el SDK)
di/            Módulos de Hilt
```

Los ViewModels solo conocen la interfaz `ImpresoraEtiquetas`. Por eso las pruebas corren sin impresora, y cambiar de marca solo implica escribir otra implementación.

## Cómo compilar

1. **Descarga el SDK de Brother.** Por su licencia no se incluye en el repositorio. Bájalo del [Brother Developer Center](https://support.brother.com/g/s/es/dev/en/mobilesdk/android/index.html) (Brother Print SDK for Android, versión 4) y copia `BrotherPrintLibrary.aar` en `app/libs/`.
2. Abre la carpeta en Android Studio (Ladybug o más nuevo, JDK 17) y deja que sincronice Gradle.
3. Pruebas unitarias: `./gradlew test`
4. Pruebas de interfaz (con un emulador o teléfono conectado): `./gradlew connectedAndroidTest`
5. Instalar: `./gradlew installDebug`

## Cómo usarla

1. Enciende la QL-1110NWB y emparéjala desde **Ajustes > Bluetooth** del teléfono.
2. En la app, ve a **Configuración**, da el permiso de Bluetooth, elige la impresora y el tamaño de etiqueta.
3. Imprime una **etiqueta de prueba**.
4. En **Nueva**, llena los datos y toca **Imprimir**.

> Si el texto sale atravesado con tu rollo, cambia `Rotate90` por `Rotate270` en `BrotherQlImpresora.kt`.

## Siguiente paso

Mandar el historial directo al servidor del laboratorio mediante una API, en lugar de exportar el CSV a mano.

## Historia

Empezó como una prueba rápida basada en el ejemplo del SDK de Brother: un solo botón, la MAC escrita en el código y un `Thread` sin manejo de errores. Esta versión la reescribe con arquitectura por capas, captura de datos, QR, historial, exportación, configuración y pruebas.

## Licencia

[MIT](LICENSE). El SDK de Brother tiene su propia licencia y no forma parte de este repositorio.
