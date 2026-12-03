# PichiX — Historial de cambios

Formato de versión: `x.y.z` — `z` (PATCH) sube de **0 a 100** al entregar cambios; al llegar a 100, `y` (+1) y `z` = 0 (igual si `y` llega a 100 con `x` +1).

La versión vive en `app/version.properties`. Compilar **no** la modifica; usar `./gradlew :app:bumpVersion` (o editar el archivo) solo cuando haya cambios reales.

**Convención de entradas:** en cada versión se listan cambios como **Añadido**, **Actualizado**, **Corregido** o **Eliminado**.

---

## v0.2.51 (Diciembre 2026)

### Añadido
- **Modo Smart** (Ajustes → Ritmo de clic): aprende de **todas** las ofertas que el bot ha visto en 30 días (VISTA, ACEPTADA, RECHAZADA, PERDIDA; cada oferta cuenta una vez aunque tenga varias filas) en qué **tramos cortos de 5 a 15 minutos** salen más, por día de la semana, y solo pulsa Refresh en esos tramos (empieza 2 min antes de cada uno). Ajustes: duración del tramo (15 por defecto), % del mejor tramo del día (40) y mínimo de ofertas vistas antes de recortar (20; con menos, clica siempre). Los demás días aportan un 25 % (suavizado) para no depender de 4 muestras. Se recalcula cada hora. Sustituye a «Clic solo en horas buenas» (activar uno apaga el otro). «Ver horarios de clic» muestra la semana y cuánto tiempo clica hoy. Mismo camino de espera que el modo por horas: el clic dentro de franja no cambia.

---

## v0.2.50 (Noviembre 2026)

### Actualizado
- **Inicio como centro de mando**: botón grande **Activar bot / Pausar bot** en la tarjeta de estado (misma lógica y comprobaciones que el interruptor de la cabecera), motivo de la pausa en el subtítulo (bloque tomado, navegación manual, «Esperando franja: próxima a las HH:mm» cuando «Clic solo en horas buenas» está esperando) y «Último ciclo: hace N s» del observador, refrescado cada 5 s mientras Inicio está visible.
- **Ajustes partido en pantallas**: la pestaña Ajustes es ahora un **índice** en 4 grupos (Básico, Motor, Datos, Aplicación) con 12 secciones y un resumen de una línea de su valor actual (permisos OK/falta, paquete Flex, intervalo de clic, aceptar automático, pausas, tema, versión…). Cada fila abre **solo esa sección** a pantalla completa (`ConfigSectionActivity`), con su botón Guardar; al salir con cambios sin guardar pregunta Guardar / Descartar / Cancelar. «Todos los ajustes» abre la vista completa con buscador y atajos, como antes. Mismo formulario y mismo guardado por debajo (`FlexConfigFragment` en modo sección).
- «Configurar» en la lista previa de Inicio y el aviso de «paquete Flex sin configurar» abren directamente la sección Amazon Flex.

---

## v0.2.49 (Noviembre 2026)

### Corregido
- **Tarifas marcadas «sin guardar» para siempre**: editar una regla detallada o cambiar el modo guardaba al instante pero dejaba la pestaña marcada como pendiente (punto en la barra, « •» y aviso «Cambios sin guardar en Tarifas» al salir). Solo la tarifa rápida (que sí tiene botón Guardar) mantiene esa marca.
- **Historial de APKs**: ya no calcula el SHA-256 de APKs copiados a mano en el hilo de la interfaz (podía congelar al abrir el historial).

### Actualizado
- **Botón atrás**: desde cualquier destino vuelve a Inicio; desde Inicio sale de la app.
- Al recrear la pantalla (cambio de tema, importar respaldo) se conserva la página abierta.
- Inicio: una oferta nueva solo refresca el resumen del día, no los interruptores.

---

## v0.2.48 (Noviembre 2026)

### Actualizado
- **Navegación**: el sidebar de 9 iconos de 8 sp se sustituye por una **barra inferior de 5 destinos** — Inicio, Reglas (Tarifas · Alertas), Actividad (Historial · Calendario · Log bot), Análisis (Estadísticas · No tomadas) y Ajustes — con sub-pestañas cuando el destino tiene varias páginas. Las 9 páginas y sus índices no cambian (`navigateToTab`, avisos de cambios sin guardar), solo el «cascarón». Los cambios sin guardar de Ajustes se marcan con un punto en la barra y « •» en la sub-pestaña. La opción «Mostrar nombres» ahora aplica a la barra inferior. La **Ayuda** pasa a un botón `?` en la cabecera.
- **Inicio**: estado del bot con tipografía mayor, **lista previa** que solo aparece si falta algo (accesibilidad, paquete de Flex; recomendados: acceso a notificaciones y exclusión de ahorro de batería) con un botón para arreglarlo, y **resumen de hoy** (vistas, aceptadas, perdidas, ganado) con la última oferta y hace cuánto. Las estadísticas se leen en segundo plano.
- **Ajustes**: fila de **atajos a secciones** arriba (expanden la sección y se desplazan hasta ella).
- Pestaña «Análisis» renombrada «No tomadas» (es lo que muestra); «Home» → «Inicio», «Config» → «Ajustes».

### Corregido
- Búsqueda de Config en Android 8.x (API 26-27): `TextView.isAllCaps` exige API 28 y podía cerrar la app; ahora tiene alternativa compatible.
- Lint: `android:tint` → `app:tint` en la pantalla de Conexión con PC.

### Eliminado
- Sidebar y `CategoryUiHelper.applySidebarCategoryUi`, y 6 drawables que solo usaba el sidebar.

---

## v0.2.47 (Noviembre 2026)

### Eliminado
- **Pestañas «Simulador» y «Revisión»** (eran marcadores de posición sin función) del sidebar y de la navegación, junto con `StubTabFragment`.
- **Recursos sin uso** (~2 800 líneas): 11 layouts huérfanos (entre ellos `fragment_config.xml`, `fragment_filtros.xml`, `fragment_simulador.xml`, `fragment_tarifas_classic.xml`), 36 drawables, 74 strings y el array `default_tab_entries`. Se calcularon por referencias reales (R/@ref) con cierre transitivo.

### Actualizado
- **CI**: `checkout` v7, `setup-java` v6, `setup-gradle` v6 y `upload-artifact` v7 (las anteriores usaban Node 20 deprecado).
- **Lint informativo** en el CI (`lintDebug`): no bloquea el build; sube el informe HTML como artefacto y deja el recuento de errores/avisos en el resumen de la ejecución.

---

## v0.2.46 (Noviembre 2026)

### Actualizado
- **El APK del Release ahora es de tipo release** (R8, no debuggable) firmado con la misma clave estable: arranca y corre más rápido que el debug anterior y se instala como actualización encima. Sin secretos de firma (PR de forks) el CI sigue compilando debug.
- **Camino caliente del servicio de accesibilidad**: ya no se crea un `AppSettings` ni se reparsean/convierten a conjunto los paquetes vigilados en cada evento; `MonitorPackages` cachea el resultado mientras no cambie el ajuste; se elimina una llamada sin efecto a `FlexForegroundGate`.
- Lógica pura de las reglas de tarifa extraída a `TariffMath` (mismo comportamiento) para poder probarla.

### Añadido
- **Medición de ciclos del observador** (`ObserverTiming`): registra media y máximo del tiempo de cada ciclo en el hilo principal y avisa en el log del bot («Ciclo lento del observador…», máx. 1 vez/min) si uno pasa de 150 ms. Sirve para decidir con datos si hace falta mover el motor a otro hilo.
- Tests unitarios: `TariffMath` (modos de pago, ventanas que cruzan medianoche, duración, días) y `FlexGrabberEvaluator` (parseo de pago, hora de inicio y duración).

---

## v0.2.45 (Noviembre 2026)

### Corregido
- **CSV de ofertas independiente del idioma del móvil**: precio, $/h y duración se escriben siempre con punto decimal (`Locale.US`). En un móvil con coma decimal las columnas se desplazaban y historial, estadísticas, calendario y análisis salían vacíos o erróneos. También en las firmas de deduplicación y en los textos de razón.
- **Respaldo automático**: se excluyen las prefs y la bandeja del Centro de control (contienen su token) además del token de actualización.

### Actualizado
- **Registro de ofertas fuera del camino crítico**: `OfferLogCsvStore` encola la línea y un hilo propio la escribe (antes `appendText` en el hilo principal del servicio por cada oferta). Las lecturas vacían la cola antes de leer, así que siempre ven lo último.
- **Caché de parseo del CSV**: se actualiza de forma incremental al añadir entradas y se invalida si el fichero cambia; ya no se relee ni parsea todo el historial en cada consulta. Cabecera comprobada una vez por proceso (solo la 1.ª línea). Bloqueo único compartido entre instancias (antes cada instancia tenía el suyo).
- Arranque: la lectura del CSV (avisos de franja pico, horas buenas) y el precalentamiento de la caché pasan a un hilo de fondo.
- `DayLogActivity` lee, exporta e importa a través del almacén (cola, bloqueo y caché consistentes).

### Añadido
- Tests unitarios del formato/parseo del CSV bajo locales con coma decimal.

---

## v0.2.44 (Noviembre 2026)

### Añadido
- **Actualización desde GitHub Releases** (Config → «Actualización»): campo de token (oculto, con mostrar/ocultar), botón «Buscar actualización» (compara versiones numéricamente contra el último Release), diálogo con notas y tamaño, y «Descargar e instalar». Descarga a `.part`, valida tamaño y SHA-256 (asset `.sha256` o notas) y sigue las redirecciones a mano sin reenviar el token al host de destino.
- **Historial de APKs**: cada APK se guarda como `PichiX-vX.Y.Z.apk` en `Android/data/com.oceanlab.pichix/files/apk_history/` con `index.json` (versión, versionCode, fecha, tamaño, SHA-256, notas). Por versión: Instalar, Compartir, Exportar (SAF) y Eliminar; «Borrar antiguas» conserva las N más recientes (N configurable, por defecto todas; nunca borra la instalada). Aviso explícito sobre instalar versiones con versionCode menor.
- El Release de CI incluye ahora `PichiX-vX.Y.Z.apk.sha256`.
- Permiso `REQUEST_INSTALL_PACKAGES`; reglas `backup_rules.xml` y `data_extraction_rules.xml` que excluyen el token (`app_update`) y `apk_history/` de los respaldos.
- Tests unitarios: comparación de versiones, parseo del release e índice del historial.

---

## v0.2.43 (Noviembre 2026)

### Añadido
- **Ver horarios de clic** (Config): lista Lun–Dom con las franjas en las que el bot pulsa Refresh. Con la opción activa se ven debajo del ajuste; el botón abre el detalle (estado, tomas ACEPTADA y día de hoy). Sirve también con el interruptor apagado, como vista previa.

---

## v0.2.42 (Noviembre 2026)

### Añadido
- **Clic solo en horas buenas** (Config, desactivado por defecto): con el bot encendido no pulsa Refresh fuera de las franjas aprendidas del historial (~30 días, tomas ACEPTADA por día de la semana). Si hay pocas tomas, clica siempre. Recalcula al arrancar, al tomar bloques y cada ~12 h. En espera: notificación «Esperando HH:mm», overlay sigue en ON.

---

## v0.2.41 (Noviembre 2026)

### Añadido
- **Exportar ciclos Refresh** (Config y Ver ciclos): genera un JSON solo con ciclos, límite aprendido, avisos/pausas y clics en curso, para enviarlo y analizar el proceso.

---

## v0.2.40 (Octubre 2026)

### Actualizado
- **Aviso/pausa Refresh**: actúa desde el primer banner (no espera 5 ciclos; las últimas 5 detenciones largas solo afinan). Los ciclos cortos de después, cuando Flex sigue «caliente», ya no bajan el límite.
- Tras «demasiados toques» la pausa dura al menos el tiempo del ciclo normal (o el mínimo de Config, el que sea mayor), para que el siguiente cartel no salga antes.

---

## v0.2.39 (Octubre 2026)

### Actualizado
- **Ciclos Refresh**: la ventana pasa a tabla. Primera fila: nº, clics, ritmo, tiempo activo, hora del banner y aviso/pausa. Segunda fila: el resto (rango, espera, intervalos, ráfaga, último min).

---

## v0.2.38 (Octubre 2026)

### Corregido
- **Ritmo de clics Refresh**: ya no baja con el reloj al abrir «Ver ciclos». Se calcula solo con el tiempo entre clics reales (sin pausas largas ni el rato mirando la pantalla). La lista se actualiza cuando hay un clic nuevo, no cada 2 s.

---

## v0.2.37 (Octubre 2026)

### Corregido
- **Contador Refresh**: el ciclo en curso (clics, avisos, pausa) se guarda en disco; ya no se pierde al cerrar la app o matar el proceso.
- El respaldo completo restaura los ciclos Refresh como sección propia (antes solo si se importaba configuración).
- Si el % de aviso es mayor o igual que el de pausa, se ajusta para que el aviso suene antes.
- No se pulsa Refresh si ya hay banner de bloqueo o captcha en pantalla.
- La ventana de ciclos usa lista reciclada, se actualiza sola cada 2 s y muestra el avance hacia el límite.

### Añadido
- Pruebas JVM de las reglas del contador (`RefreshClickMathTest`: umbrales, mediana, ciclos, dedup, ritmo).

---

## v0.2.36 (Octubre 2026)

### Añadido
- **Ventana Ciclos Refresh** (Config → Pausa → Ver ciclos): cada ciclo va desde un banner «demasiados toques» hasta el siguiente. Muestra tiempo total, espera hasta el primer clic, tiempo dando clic, cantidad de clics (ráfaga/normales), ritmo, intervalos, huecos de más de 10 min, y si hubo aviso o pausa preventiva. El ciclo en curso se ve en vivo.

### Actualizado
- El contador ya no borra la racha al pausar o apagar el bot: el ciclo sigue hasta el próximo banner. Se guardan hasta 80 ciclos (entran en el respaldo completo).
- **Firma estable** PC (Android Studio) y GitHub Actions con la misma clave. Guía: `docs/FIRMA.md`. El APK de CI ya se instala encima del compilado en el PC.

---

## v0.2.35 (Octubre 2026)

### Añadido
- **Contador de clics Refresh** (Config → Pausa): cuenta cada Refresh; en la primera detección del banner «demasiados toques» guarda a cuántos clics salió, el tiempo que pasó y el ritmo (clics/min). Con esa memoria (mediana de las últimas 5 detenciones) avisa al acercarse (80 % por defecto) y hace una **pausa preventiva** (92 %) antes de llegar. Datos visibles en Config y en el respaldo completo.
- **Captcha / «¿eres un bot?» durante la toma**: si aparece al abrir la oferta o tras Schedule, la oferta intentada queda en el historial como PERDIDA («Verificación anti-bot») y el bot se pausa **sin reanudación automática**.

### Corregido
- Ofertas intentadas que no aparecían en el historial: se registran aunque el bot se apague a mitad de la toma, aunque empiece otra toma mientras se esperaba la confirmación, y sin que el filtro de duplicados las oculte.
- **Sonó y no llamó**: si Flex confirma «scheduled» después de que la toma se marcara sin confirmación (hasta 5 min), se reclasifica ACEPTADA y se hace la llamada.
- **Llamó y no sonó**: el sonido previo a la llamada usa el canal de alarma (se oye con el móvil en silencio) y, si el tono elegido no se puede abrir, usa el tono por defecto en vez de saltarse el sonido.
- La pausa por captcha en la lista ya no depende de tener activada la «pausa por texto»; usa el ajuste «Pausar si aparece captcha».

---

## v0.2.34 (Octubre 2026)

### Añadido
- **Respaldo completo** (Inicio y Config): exportar/importar en un JSON configuración, tarifas, alertas, historial CSV, sugerencias de análisis, ajustes del dashboard y logs de archivo; diálogo para elegir secciones al restaurar (compatible con respaldo solo-config y tarifas legacy).
- **CI en GitHub Actions**: cada push a `main` compila el APK y publica el Release `vX.Y.Z`; ramas/PR dejan el APK como artefacto. Firma estable opcional por secretos. Ver `CLAUDE.md`.

### Corregido
- Compilación Kotlin en `CallOnBlockHelper`: `return@scheduleDial` sin etiqueta de lambda (v0.2.33 no compilaba).

---

## v0.2.33 (Octubre 2026)

### Añadido
- **Avisos de franja pico**: con el bot apagado, notifica antes de las horas en que más se detectan ofertas (historial ~30 días). Configurable en Config (anticipación y mínimo de ofertas).
- **Calendario** (pestaña tras Historial): rutas aceptadas del mes por **fecha del bloque** (no del take), con precio, horario y $/h. Metas por día de la semana.

### Corregido
- **Sonido + llamada al tomar**: el `playThen` ya no pierde el callback si otra alerta corta el audio; se difiere el sonido de clic cuando el take va a sonar+llamar; la dedup de llamada se libera si el Intent falla.

---

## v0.2.32 (Septiembre 2026)

### Corregido
- Compilación Kotlin: etiqueta `$/h bajo el mínimo` escapada (`\$`) en `NotTakenCause.HOURLY_MIN`.

---

## v0.2.31 (Septiembre 2026)

### Añadido
- **Análisis** (pestaña tras Estadísticas): ofertas no tomadas — resumen, sugerencias de reglas, casi-pasan, buenas no tomadas, motivos, rangos de pago, estaciones sin cobertura y pérdidas al tomar. Periodos Hoy / 7d / 30d / Todo.
- Motor `NotTakenAnalysis` (Flex): re-diagnóstico de «Ninguna regla coincide» contra tarifas actuales; baseline de «buena» por P25 de aceptadas ($/h y pago).

### Corregido
- Rechazos de lista se registran como **RECHAZADA** (antes VISTA); omisiones SKIP siguen como VISTA con nota.

---

## v0.2.30 (Septiembre 2026)

### Corregido
- **Confirmación tras Schedule**: ya no quema 50 lecturas en &lt;1 s. Poll cada 120 ms hasta 12 s; si no hay toast, el grabber **sigue buscando** y se vigila el hub 10 s más (reclasifica ACEPTADA si llega «Offer scheduled» tarde).
- **Pausa + llamada al tomar**: el toast/alerta «Offer scheduled» alimenta el flujo de toma (incl. regla «Tomado»); no llama por fuera de ese flujo. Compat: alerta con «llamar» sobre scheduled sigue disparando la llamada al confirmar.
- **PERDIDA «Someone else reserved»**: ya no pausa por «auto pause on reserved» (es miss de toma, no reserved genérico).
- **Estadísticas**: crash del MaterialDatePicker al elegir rango/día (fragment no asociado al manager).

### Actualizado
- Prioridad de velocidad: el clic Schedule y el grabber no se ralentizan; solo la confirmación espera el toast de Flex.

---

## v0.2.29 (Septiembre 2026)

### Corregido
- **Pausa al tomar bloque**: al confirmar ACEPTADA se pausa antes de llamar; el toast in-app cuenta para el outcome; un blip de primer plano (marcador) ya no cancela el flujo en silencio.
- **Llamada tras sonido**: si «repeticiones antes de llamar» es 0 pero el sonido de oferta está activo, espera esas repeticiones; no dispara la llamada en paralelo con observadores durante la toma.
- **PERDIDA / seguir activo**: durante la toma no se pausa por banners de throttle ambiguos ni por alertas/llamadas del dispatcher; frases genéricas («try again later») solo cuentan con contexto de demasiados toques.

---

## v0.2.28 (Septiembre 2026)

### Actualizado
- **Home · Conexión con PC**: switch para activar/desactivar el enlace; debajo, texto enlace «Configurar IP, puerto y token» que abre la pantalla de detalle.

---

## v0.2.27 (Septiembre 2026)

### Añadido
- **Home**: acceso rápido «Conexión con PC» (abre el panel de CentroControl y muestra el estado del enlace).

---

## v0.2.26 (Septiembre 2026)

### Corregido
- **Buscar en Configuración**: filtra opción a opción (no toda la sección/card). Solo deja visibles las filas cuyo texto coincide; al limpiar restaura hints colapsados y layouts de modo.

---

## v0.2.25 (Septiembre 2026)

### Corregido
- **Compilación**: `ConfigSearchFilter` usa `java.text.Normalizer` (el import de Android no existía).

---

## v0.2.24 (Septiembre 2026)

### Añadido
- **Buscar en Configuración**: campo de búsqueda arriba del listado para filtrar secciones y opciones que coincidan (sin distinguir mayúsculas ni acentos).

### Actualizado
- Sección **Centro de control** también se puede plegar/desplegar como el resto.

---

## v0.2.23 (Septiembre 2026)

### Corregido
- **PERDIDA / miss**: el bot ya no pausa al fallar en detalle u otras abandonos sin aceptación; usa «continuar tras miss» (`flexContinueOnTakeMiss`, por defecto activo). Solo pausa con `autoPauseAfterAccept` en aceptación real, simulación/abrir detalle intencional, o mismatch con quedarse en pantalla.

### Añadido
- **Llamar al tomar bloque**: opción «Repeticiones de sonido antes de llamar» (0 = marcar al instante; N = reproducir N veces y luego llamar, respetando también la espera en ms).

---

## v0.2.22 (Septiembre 2026)

### Corregido
- **Activar bot**: si el motor estaba en «Navegación manual» (FAB ⏸ o comando PC), el switch del header ya no se queda en naranja sin arrancar: al activar se reanuda el motor (igual que el botón flotante ON).

---

## v0.2.21 (Septiembre 2026)

### Corregido
- **Conexión con PC**: cursor de texto visible en IP / puerto / ruta / token (`textCursorDrawable` + `colorControlActivated`).

### Nota (Centro de control PC)
- El servidor PC debe ser **1.1.2+** (protocolo `up` + pestaña Historial + pestañas de ajustes). La versión 1.0.0 ignoraba los lotes del teléfono y solo mostraba logs desde el momento de conexión.

---

## v0.2.20 (Septiembre 2026)

### Corregido
- **Conexión con PC**: campos de IP, puerto, ruta y token visibles (estilo `PichiXTextInputLayout` + color de texto). Ya no es un único campo URL poco claro / invisible.

### Actualizado
- Pantalla de conexión: IP, puerto (8765), ruta (`/agent`) y token por separado; vista previa de la URL `ws://…`; la ruta ya no está forzada a `/agent` si la PC usa otra.

---

## v0.2.19 (Septiembre 2026)

### Corregido
- **Centro de control**: JSON de reglas de tarifas se envía compacto (sin pretty-print) para no hinchar el `hello` ni congelar la UI de la PC.

---

## v0.2.18 (Septiembre 2026)

### Añadido
- **Tarifas en la PC**: resumen de reglas detailed + JSON editable (además del modo y los mínimos classic).
- Schema `settingsLayout=tabs` / `settingsGroupsAsTabs` para que el Centro de control pinte cada grupo como pestaña (requiere PC con soporte).

### Actualizado
- Límite de strings en `set_settings` subido a 200 000 caracteres (necesario para el JSON de reglas).
- PROTOCOLO: documenta pestañas por grupo y dónde ver ofertas (carriles + Historial).

---

## v0.2.17 (Septiembre 2026)

### Corregido
- **PichixDashboard**: constantes de grupos (`G_HOME`, etc.) movidas al propio `object` — un `companion object` dentro de un `object` no es válido en Kotlin y rompía `compileDebugKotlin`.

---

## v0.2.16 (Septiembre 2026)

### Actualizado
- **Centro de control · Ajustes**: el schema sigue la organización de la app — **Home**, **Config** (Control del bot, Ritmo, En Flex, Pantalla y ofertas, Pausas, Diagnóstico, Preferencias), **Tarifas** y **Alertas**. Más ajustes expuestos (bot, overlay, ráfaga duración, pausas, llamadas, logs…).
- Al aplicar cambios desde la PC se sincronizan FGS, overlay, logs y UI (como al guardar en el teléfono).
- Las pestañas solo de consulta (Historial, Estadísticas, Log, Simulador, Revisión) no tienen ajustes remotos; las reglas detailed de Tarifas se editan en el teléfono.

---

## v0.2.15 (Septiembre 2026)

### Añadido
- **Centro de control (PC)**: enganches del paquete `dashboardcontrol` (Manifest `INTERNET` + activity, `PichixDashboard.init`, BotEventLog / PichiFileLog BOT / OfferLogger, botón Config → «Conexión con PC»).
- Sin PC o con enlace desactivado el bot sigue igual (early-return en `@Volatile`).

### Rendimiento
- Costo de enganches con conexión **activada** (10 000 llamadas, hot path = lectura `@Volatile` + `offer` a cola, sin JSON/disco/red): media **~0,15 µs** (`onBotEvent`) / **~0,13 µs** (`onFileLog`) — umbral &lt; 20 µs.
  - Nota: en este entorno no había `JAVA_HOME` (no se pudo `./gradlew :app:assembleDebug`); la cifra es el microbench estructural del mismo camino. Revalidar en AS tras activar el enlace con `System.nanoTime()` si quieres el número exacto en el APK.

---

## v0.2.14 (Septiembre 2026)

### Corregido
- **Criterios de pago por reglas**: el modo «Por pago por hora» solo exige $/h. El AND ($/h + pago de bloque) solo aplica si eliges «Por $/h y pago de bloque (ambos)» en la **misma** regla. Reglas distintas se evalúan por prioridad (primera que cumpla).

### Añadido
- Modo de pago **Por $/h y pago de bloque (ambos)** en el editor de tarifas.
- Script `scripts/pack-delivery.ps1` y regla Cursor: tras cada cambio → commit/push a GitHub + ZIP completo + ZIP solo de ficheros cambiados en `dist/`.

---

## v0.2.13 (Septiembre 2026)

### Corregido
- **Horario de inicio del bloque**: parsea `4 AM` / `6 AM` (sin `:00`). Si el filtro de franja está activo y no se puede leer la hora → **no toma** (antes dejaba pasar).
- **Confirmación ACEPTADA**: no marca scheduled por dumps largos de la lista Offers; mensajes Flex más cortos.
- **Stats date picker**: evita crash si el fragmento ya no está asociado al FragmentManager.
- **Pack diagnóstico**: resumen de 7 días + bloques con inicio &lt; 06:00; aviso si falta el log del bot.

---

## v0.2.12 (Septiembre 2026)

### Añadido
- **Pack diagnóstico (ZIP)**: en Home y Config → Log. Incluye resumen de tomas con hora local (destaca 00–05), CSV de ofertas, config/reglas de tarifas y alertas, logs bot/UI y crash. Pensado para compartir y analizar fallos (p. ej. tomas fuera de franja).

---

## v0.2.11 (Junio 2026)

### Actualizado
- **Captura más rápida**: ráfaga espera la lista tras Refresh (no evalúa la pantalla anterior); el grabber no interfiere durante toma (detalle/Schedule); cache de view-ids y una sola lectura de lista por ciclo (menos recorridos Accessibility).

---

## v0.2.10 (Junio 2026)

### Añadido
- **Config → Comportamiento Flex**: «Seguir tras oferta perdida» (activo por defecto) — si no pudo tomar el bloque, el bot sigue intentando. «Pausar al tomar bloque» controla la pausa tras aceptar con éxito.

---

## v0.2.9 (Junio 2026)

### Añadido
- **Alertas**: secciones colapsables (General, Nueva regla, Reglas). Cada regla también se expande/colapsa.
- **Volumen de alerta**: slider 0–100 %, opción «Forzar volumen al alertar» (canal alarma + sube volumen del sistema) y vibración.

### Actualizado
- **Tema**: colores del SeekBar, toggles segmentados y botones alineados con tema claro/oscuro.

---

## v0.2.8 (Junio 2026)

### Actualizado
- **Alertas**: cada regla tiene su selector **Notificación / Mensaje Flex / Ambos** (nueva regla, edición y tarjeta de regla). Sección reorganizada: General, Nueva regla, Reglas configuradas. Estado de acceso a notificaciones y accesibilidad.

---

## v0.2.7 (Junio 2026)

### Corregido
- **Confirmación al tomar**: evalúa toast, banner y notificación por separado (evita falsos «unavailable»). Aceptada si Flex muestra scheduled en cualquiera de esas fuentes.
- **Alertas «offer scheduled»**: también se evalúan en mensajes flotantes in-app (accesibilidad), no solo en notificaciones del sistema.

### Añadido
- **Alertas → Origen**: cada regla indica si vigila **Notificación**, **Mensaje Flex** (flotante/banner) o **Ambos**.

---

## v0.2.6 (Junio 2026)

### Corregido
- **Tomar oferta**: tras pulsar Schedule el bot espera el mensaje de Flex. **Aceptada** solo si aparece scheduled/programado; **Perdida** si block unavailable. El motivo en el log es el texto que muestra Flex.

---

## v0.2.5 (Junio 2026)

### Corregido
- **Historial**: intento de tomar sin éxito → **Perdida** (💨 MISS): no abre tarjeta, detalle no carga, Schedule no encontrado, bloque ya no disponible, etc. **Rechazada** queda solo para descarte explícito; cancelación en Flex → **Cancelada**.

---

## v0.2.4 (Junio 2026)

### Corregido
- **Historial**: ofertas que no cumplen reglas/tarifas se registran como **Vista** (👁), no Rechazada. Rechazada queda para cuando se descarta la oferta (Cancel, detalle distinto con acción cancelar, fallo al tomar, etc.).

### Añadido
- **Reanalizar tras Refresh** (Config → Clics): tras pulsar Refresh, relee la pantalla con reintentos rápidos y evalúa ofertas en el mismo ciclo (activado por defecto).

---

## v0.2.3 (Junio 2026)

### Corregido
- **Tomar oferta sin espera**: eliminado el retardo fijo de 650 ms. Tras abrir la tarjeta, valida al instante; si Offer Details aún no cargó, reintenta automáticamente (hasta 50 ciclos, sin pausa configurable) y pulsa Schedule en cuanto la verificación es correcta.

---

## v0.2.2 (Junio 2026)

### Corregido
- **Espera antes de llamar**: el campo configurable ya no retrasa Schedule ni la toma de oferta; la oferta se procesa al abrir detalle (650 ms fijos internos). **Espera antes de llamar (ms)** vive en «Llamar al tomar bloque» y aplica a Schedule, notificación programada y alertas con «Llamar».

### Actualizado
- Respaldos con la clave antigua `flex_offer_take_detail_delay_ms` migran a `call_on_block_delay_ms`.

---

## v0.2.1 (Junio 2026)

### Añadido
- **Sonido al pulsar oferta**: repetitions, probar, detener y tono del sistema (como alertas).
- **Espera en detalle (ms)**: configurable antes de validar / Schedule tras abrir Offer Details.

### Actualizado
- Log de tarifas: «Ninguna regla de tarifa coincide» sin nombre de estación.
- Cabecera del bot: bandeja **HORAS** (suma de horas de bloques aceptados), no millas.

---

## v0.2.0 (Junio 2026)

### Añadido
- **Config → Si lista y detalle no coinciden** (Offer Details, pantalla de Schedule/Cancel): toggle exclusivo **Sonido y quedarse** vs **Cancelar oferta** (Cancel + confirmación); sonido de aviso configurable.

### Corregido
- **Rechazo falso en detalle**: si la lista ya validó la oferta y el pago coincide, se reutilizan datos de la lista cuando Flex no parsea bien el detalle.
- Log de rechazo en detalle incluye qué se leyó en pantalla (`Leído: pago=…, horario=…`).

---

## v0.1.100 (Junio 2026)

### Añadido
- **Verificación lista ↔ detalle** al tomar oferta: compara pago, estación y horario; rechaza si el bloque ya no está disponible o los datos no coinciden (clic erróneo / oferta que desapareció).
- **Sonido al pulsar oferta** en Config (junto a Aceptar automáticamente): opcional, con tono o archivo propio.
- **Log detallado**: motivo concreto al tomar o no tomar (criterio clásico, regla de tarifa, mismatch, Schedule, etc.).
- **Fecha del bloque** en historial y export TXT (formato corto, p. ej. «vie 15») junto al horario.

### Actualizado
- Las ofertas rechazadas en lista se registran siempre con el motivo específico (no solo «Criterio grabber»).

---

## v0.1.99 (Junio 2026)

### Actualizado
- **Paquete Flex (Config)**: valor por defecto `com.amazon.flex.rabbit, com.amazon.rabbit`; texto de ayuda e hint del campo aclaran el nombre real de la app y que se pueden listar varios paquetes separados por coma (notificaciones y detección de primer plano).

---

## v0.1.98 (Junio 2026)

### Corregido
- **Crash tras importar / al abrir Alertas**: `FlexAlertasFragment` usaba `settings` en `onCreateView` antes de inicializarlo; ahora se carga en `onCreate` (ViewPager puede crear la vista al recrear la actividad).

---

## v0.1.97 (Junio 2026)

### Corregido
- **Importar configuración**: cada clave se valida por separado; si un valor es inválido no se importa, se conserva el ajuste local previo y aparece en la pantalla de resultado como «omitido» con el motivo.
- **Crash tras importar**: `applyImportedConfig` con comprobación de fragmento adjunto, try/catch y `recreate()` del tema diferido; recarga de Config envuelta en try/catch; receptor de Home sin `requireContext()` si no está adjunto.

---

## v0.1.96 (Junio 2026)

### Corregido
- **Crash al abrir la app**: `SoundPickerHelper` se registraba en `onViewCreated` (demasiado tarde); ViewPager precarga Config y lanzaba `IllegalStateException`. Registro movido a `onCreate` en Config y Alertas.
- **Historial**: contenedor de ofertas vuelve a `LinearLayout` con estilo Card (FrameLayout directo con `orientation` rompía el layout).
- **Log bot / toggles**: inicialización del filtro tras crear el adapter; casts seguros en `SegmentedToggleStyle`.

---

## v0.1.95 (Junio 2026)

### Actualizado
- **Presentación por pestaña**: Home (estado → accesos → tema → respaldo al final); Config (menos secciones abiertas, nota banner Flex); Historial (KPIs desplazables + vacío); Alertas/Tarifas/Estadísticas/Log bot con toggles legibles en tema claro y oscuro (`SegmentedToggleStyle`).

### Corregido
- **Tema**: filtros del Log bot y rango de Estadísticas ya no usan fondo blanco fijo en modo oscuro; botones de texto con acento del tema; inputs de Alertas con colores de texto/hint correctos.

---

## v0.1.94 (Junio 2026)

### Corregido
- **Crash / estabilidad**: lectura del banner Flex envuelta en try/catch; servicio de accesibilidad no actúa antes de inicializar el lector; importación y recarga de Config sin `requireContext()` si el fragmento no está adjunto; toggles con `safeCheck` al rellenar el formulario; flag `suppressUiEvents` evita persist/markDirty durante recarga.
- **Foco en formularios**: `formFocusHost()` resuelve el ScrollView desde el control activo (Config, Home, etc.); restauración de foco bidireccional; secciones plegables conservan el campo seleccionado.

---

## v0.1.93 (Junio 2026)

### Corregido
- **Ráfaga + banner Flex**: detecta el mensaje in-app «You've tapped too many times…» (no es notificación). Frases corregidas (`tapped too many`, `too many times`, `for too long`). Se comprueba en cada tick de ráfaga, detiene la ráfaga y pausa el bot aunque «Pausar por bloqueo» esté desactivado. La ráfaga ya no depende de tener «Clic Refresh» activado.

---

## v0.1.92 (Junio 2026)

### Añadido
- **Llamar al tomar bloque**: en Config → EN FLEX activa la llamada, el número y cuándo marcar (al aceptar con Schedule o con la notificación «programado»). En Alertas, cada regla puede tener «Llamar al coincidir» para disparar solo con notificaciones concretas.

---

## v0.1.91 (Junio 2026)

### Corregido
- **Import config**: la importación ya no se pierde al recargar la pestaña Config — el estado guardado de los campos ya no sobrescribe los valores importados; tras importar se guarda en disco, se refresca Config en vivo (sin recrear toda la app salvo cambio de tema) y se sincronizan Home/servicios. Exportar guarda antes el formulario Config si está cargado.

---

## v0.1.90 (Junio 2026)

### Corregido
- **Import/export config (definitivo)**: exportación solo desde snapshot canónico de `AppSettings`; importación borra ajustes locales (preservando bot y flags de migración), decodifica JSON y restaura cada clave con el tipo correcto vía `restoreFromBackup` (Return, ráfaga, pausa, tarifas, etc.). La UI de Config ya no sobrescribe valores importados al recargar campos.

---

## v0.1.89 (Junio 2026)

### Corregido
- **Home — exportar/importar config**: el respaldo incluye todos los ajustes efectivos (snapshot de `AppSettings`), no solo claves ya escritas en disco; al importar se borran los ajustes locales (excepto estado del bot) antes de aplicar el archivo, con tipos correctos (enteros Return, ráfaga, pausa, etc.) y valores mostrados en el informe.
- **Config**: tras importar se recargan tiempos Return y el resto del formulario; al volver a la pestaña se refrescan los segundos de paso/cooldown Return.

---

## v0.1.88 (Junio 2026)

### Corregido
- **Home — importar config**: parseo robusto (JSON con BOM, valores planos o tipados), verificación de guardado y ventana con listado de ajustes importados y omitidos antes de recargar la app.

---

## v0.1.87 (Junio 2026)

### Corregido
- **Versión**: ya no sube en cada compilación; solo con `./gradlew :app:bumpVersion` o editando `version.properties` al entregar cambios.

---

## v0.1.83 (Mayo 2026)

### Añadido
- **Home**: exportar / importar toda la configuración (JSON) con confirmación; respaldo tipado de `pichix_settings`.

### Corregido
- **Config**: compilación al guardar con switch «Aceptar automáticamente» (smart cast).

---

## v0.1.82 (Mayo 2026)

### Añadido
- **Home — acceso rápido**: switch «Aceptar automáticamente» sincronizado con Config → EN FLEX (mismo patrón que Return 2).

---

## v0.1.81 (Mayo 2026)

### Corregido
- **Estadísticas de ofertas**: el scroll ya no salta arriba al ordenar tablas, cambiar filtro de periodo o pulsar Analizar; se conserva posición y foco en el control usado (misma lógica que Config/Tarifas).

---

## v0.1.78 (Mayo 2026)

### Corregido
- **Log del bot — ráfaga**: todos los eventos durante una sesión se guardan con `burstGroupId`; migración automática de bloques `@@BURST@@` antiguos a líneas individuales en archivo.
- **Estadísticas — estaciones**: código completo entre paréntesis (sin paréntesis), incluyendo textos con paréntesis internos.

### Actualizado
- **Estadísticas**: tablas a ancho completo con bordes, filas alternas (zebra), cabeceras en negrita con títulos legibles; resumen superior con etiquetas en negrita y más separación.

---

## v0.1.77 (Mayo 2026)

### Corregido
- **Log del bot — ráfaga**: cada evento se guarda por separado (como el resto); la UI solo agrupa visualmente bajo una línea contenedora expandible/contraíble.

### Actualizado
- **Estadísticas**: estaciones por código corto; tablas ordenables por columna (toque en cabecera) en lugar de listado de texto.

---

## v0.1.76 (Mayo 2026)

### Añadido
- **Log del día**: filtro por $/h con precios redondeados (20.50 → $20/h).
- **Estadísticas**: botones Exportar / Hoy / Todo con confirmación; filtro de periodo resaltado; leyendas en negrita, máximos en negrita y mayor máximo en verde; bloque «Ofertas por $/h (redondeado)».
- **Log del bot**: filtro por tipo de evento; paginación «Cargar más»; corrección de agrupación de ráfagas.

### Corregido
- **Log del bot — ráfagas**: ya no mezcla eventos ajenos ni deja la sesión abierta tras «Ráfaga finalizada».

---

## v0.1.75 (Mayo 2026)

### Añadido
- **Log del bot — borrar Hoy / Todo**: botones con diálogo de confirmación (como Historial); texto descriptivo en una sola línea.

---

## v0.1.73 (Mayo 2026)

### Añadido
- **Log del bot — scroll del listado**: cada scroll automático en la lista de ofertas se registra (categoría SCROLL); barra de desplazamiento en el log; botones ↑ Inicio / ↓ Reciente; auto-scroll al final solo si no has subido manualmente.

---

## v0.1.72 (Mayo 2026)

### Añadido
- **Log del bot — ráfaga agrupada**: mientras dura el modo ráfaga se muestra una sola línea resumen; toque para desplegar el detalle; doble toque en cualquier línea de la ráfaga para volver a comprimir.

---

## v0.1.71 (Mayo 2026)

### Actualizado
- **Log del bot**: encolado async sin bloquear el motor; buffer RAM (~200 eventos / ~280 KB) con volcado a `pichix_bot_events.log` al llenarse; UI con debounce y lectura en hilo de fondo.

---

## v0.1.68 (Mayo 2026)

### Corregido
- **Clic Refresh / Offers**: revertido el bucle de clics a `rootInActiveWindow` (v0.1.62); lectura multi-ventana solo para pausa por banner; eliminado bloqueo del grabber por `handleBlockingScreen` y campos extra de accesibilidad que falseaban la coincidencia.

---

## v0.1.67 (Mayo 2026)

### Corregido
- **Clic Refresh / pantalla Offers**: regresión v0.1.64 — lectura une ventana activa + ventanas Flex; motor usa siempre Contiene sin mayúsculas; fallback por ids de lista de ofertas cuando el tab no aparece en el árbol.

---

## v0.1.66 (Mayo 2026)

### Actualizado
- **Estadísticas de ofertas**: botones con estilo legible; selector Todo / Un día / Rango con calendario Material; filtro por fecha en el analizador.

---

## v0.1.64 (Mayo 2026)

### Añadido
- **Log del bot** (pestaña lateral): registro en vivo de activación, pausas, intentos de oferta, cambios de pantalla, ráfaga, Return y clics.
- **Estadísticas de ofertas** (pestaña lateral): botón Actualizar con ofertas por día, mejores franjas horarias, días de la semana y estaciones top (desde CSV).

### Corregido
- **Demasiados clics / captcha**: aviso flotante dibujado sobre Flex (snackbar/banner), no ventana modal — lectura desde todas las ventanas Flex + hint/stateDescription; reacción más rápida a cambios de texto en pantalla.

---

## v0.1.62 (Mayo 2026)

### Actualizado
- **Config — reorganización completa**: orden por flujo del usuario (permisos → Flex → control → ritmo → en Flex → pantalla → pausas → diagnóstico); banner de permisos; hints colapsables unificados en Overlay, Pause y Log; sección Clics dividida en Ritmo y Pantalla/ofertas; títulos en español; footer con aviso de guardado.

---

## v0.1.59 (Mayo 2026)

### Corregido
- **Config — foco y scroll**: retención unificada en hints colapsables, nota del motor, disparadores Return 2, toggles de visibilidad (Basic/Smart, ráfaga, offer rank) y al volver del selector de sonidos; eliminado doble `runRetainingScrollAndFocus` en motor de clics; RecyclerView y filas de disparador ya no roban foco.

---

## v0.1.58 (Mayo 2026)

### Actualizado
- **Config — Clics del bot (resto)**: botón Refresh, coincidencia de texto, pantalla de ofertas y nota final con hints colapsables; criterio «Mejor de pantalla» agrupado; separadores entre bloques.

---

## v0.1.57 (Mayo 2026)

### Actualizado
- **Config — Clics del bot**: Basic/Smart compactos con iconos y leyendas; Refresh, ráfaga, scroll y elección de oferta en una línea con switch; hints colapsables antes de cada separador; tiempos de ráfaga en filas compactas.

---

## v0.1.56 (Mayo 2026)

### Actualizado
- **Config — Automatización Flex**: campos de tiempo más compactos (50×34dp); leyendas más descriptivas; textos colapsables antes de cada separador.

---

## v0.1.54 (Mayo 2026)

### Actualizado
- **Config — Automatización Flex**: Return 2, aceptar auto y solo primer plano en una línea con switch; textos explicativos colapsables; tiempos Return 2 en una fila con iconos min/máx/cooldown y leyenda; disparadores con descripción colapsable; botones añadir/restaurar compactos con iconos y leyenda.

---

## v0.1.53 (Mayo 2026)

### Actualizado
- **Campos de texto**: fondo crema claro (`#FFF8F0`) en todos los inputs de la app (Config, Tarifas, filtros, bottom sheets); borde cálido acorde. En tema oscuro, tono ligeramente más claro que la tarjeta para distinguirlos.

---

## v0.1.51 (Mayo 2026)

### Actualizado
- **Config — layout**: nota del motor Flex al inicio del scroll (con Mostrar/Ocultar); permisos en una línea con botón icono; encabezados de sección más grandes; campos de tiempo con etiqueta a la izquierda y ancho para 4 dígitos; más aire en campos de entrada.

---

## v0.1.48 (Mayo 2026)

### Actualizado
- **Config — pie de pantalla**: nota informativa azul arriba del botón Guardar, con opción Mostrar/Ocultar (estado guardado); botón con icono de guardar y márgenes superior/inferior simétricos (14dp).

---

## v0.1.47 (Mayo 2026)

### Corregido
- **Foco en Config**: encabezados de sección ya no roban foco (un solo toque para colapsar); al usar switches/campos en INTERFAZ u otras secciones el scroll ya no salta a la primera sección.

---

## v0.1.45 (Mayo 2026)

### Corregido
- **Ráfaga**: al terminar la duración configurada vuelve al intervalo normal (Basic/Smart, scroll y evaluación completa); el reloj de ráfaga avanza aunque Flex no esté al frente.
- **Detección de pantalla**: observers, Return 2 y grabber solo corren con Flex en primer plano; eliminado periodo de gracia de 15 s por eventos antiguos.
- **Foco en Config**: scroll y foco se anclan al control activo al colapsar/expandir secciones o cambiar valores.

### Añadido
- **Secciones Config**: estado colapsado/expandido persistido por sección al salir y volver a la pantalla.
- **Permisos en Config**: estado visible (activado / no activado) para accesibilidad, notificaciones y superponer sobre otras apps.

---

## v0.1.44 (Mayo 2026)

### Corregido
- **Return 2 cíclico**: bloqueo por ids de lista (offer_pay, filter, recycler) y detalle (offer_details_station, pay_range, time_window); periodo de asentamiento tras retorno; limpia scroll/grabber y reanuda con scheduleWork; sin reintentos de menú al finalizar.

---

## v0.1.43 (Mayo 2026)

### Corregido
- **Return 2 en ofertas**: ya no dispara en lista de ofertas (offer_pay o filtrar = bloqueo); solo si coincide un disparador activo fuera de ofertas. Lógica simplificada sin fallback estructural.

### Actualizado
- Disparadores por defecto más específicos (sin read more / learn more genéricos).

---

## v0.1.42 (Mayo 2026)

### Corregido
- **Return 2 detección**: ya no bloquea por `offer_pay` fantasma en otras pantallas; contexto de lista = «filter offers by»/filtrar + Refresh; triggers no disparan si hay filtro de ofertas; quitado disparador «updates+schedule» (falso positivo en barra inferior); comprobación también en cada ciclo del grabber; más eventos de accesibilidad.

### Actualizado
- Disparadores por defecto con frases en español; log «Return probe» cada ~12 s con depuración activa.

---

## v0.1.41 (Mayo 2026)

### Añadido
- **Return 2 → Disparadores de pantalla**: lista editable con frases del macro por defecto; Contiene/Exacto e ignorar mayúsculas por disparador; varias líneas = AND.

### Actualizado
- **Ráfaga**: duración mín/máx hasta **3600 s (1 h)** — 240 s es válido.

---

## v0.1.40 (Mayo 2026)

### Actualizado
- **Ráfaga de clics**: duración aleatoria entre seg mín y máx (antes era un valor fijo).

---

## v0.1.39 (Mayo 2026)

### Actualizado
- **Ráfaga de clics**: evalúa ofertas visibles y acepta si cumplen criterio; sin scroll; el intervalo normal Smart/Basic queda suspendido y solo rige el ms de la ráfaga.

---

## v0.1.38 (Mayo 2026)

### Añadido
- **Return 2**: espera aleatoria entre pasos (seg mín–máx) y cooldown entre detecciones automáticas; durante el regreso el motor pausa clics/scroll y reanuda al terminar.
- **Ráfaga de clics**: intervalo aleatorio entre ráfagas (min), clic Refresh cada N ms durante X segundos; solo en pantalla de ofertas (misma regla que Clic Refresh).

### Actualizado
- Textos de ayuda: el botón ↩ de prueba es manual; el auto Return 2 solo con interruptor ON y pantallas detectadas fuera de lista.

---

## v0.1.37 (Mayo 2026)

### Añadido
- **Config → Botones flotantes**: sección con ON/OFF del bot, botón **pausa navegación** (⏸/▶) y botón **probar Return 2** (↩). Panel flotante apilado; arrastra cualquier botón para moverlo.
- **Pausa navegación**: pausa clics, scroll y Return 2 automático sin apagar el bot; ideal para revisar ventas o menús en Flex manualmente.
- **Probar Return 2**: ejecuta una vez el macro menú ≡ → Offers (misma lógica que la detección automática).

---

## v0.1.21 (Mayo 2026)

### Actualizado
- **Historial / log**: cada ciclo del grabber registra todas las ofertas visibles como VISTA; dedup por estación+$+$/h+duración+horario (ventana por defecto 90 min, hasta 4 h). RECHAZADA también deduplicada; al aceptar no se repite la misma fila.
- **Duración en log**: prioriza etiqueta `left_secondary_label` (1.5 hr, 90 min); ventana horaria con AM/PM correcto (evita 15 h cuando es 1.5 h / 10:30 AM–1:30 PM).
- **Return 2 offers**: detecta pantalla fuera de lista; abre menú ≡ (3 rayas) y pulsa Offers (macro ObserverTX-Return_2_Offers), no la pestaña Schedule.

### Corregido
- **Clic Refresh (Smart/Basic)**: el botón `primaryButton` sube al ancestro clickable; respeta Contiene/Exacto en pantalla y botón; overlay PichiX ya no bloquea el motor; Config → Clics aplica intervalo y Refresh al cambiar (sin esperar Guardar).
- **Flex en primer plano**: lógica OR (basta una señal: ventana activa Flex, cualquier ventana Flex, contenido/ids/ofertas, evento reciente); ya no bloquea si Android reporta otra app «activa» con Flex visible.
- **Config**: botón Guardar fijo abajo; solo el formulario hace scroll; secciones colapsables con chevron; scroll y foco estables al togglear/colapsar.

### Añadido
- **Mejor oferta en pantalla**: el grabber evalúa todas las filas visibles y toma la mejor (por defecto mayor $/h). Config → Clics: «Primera válida» o «Mejor de pantalla» + criterio ($/h, $ bloque, duración, empieza antes).
- **Historial estilo MakiX**: tarjetas de resumen, listado RecyclerView, export CSV/TXT, reset hoy, borrar todo, log diario detallado (`DayLogActivity`) con filtros por estado/estación e import/export.
- **Tarifas → Reglas**: al pulsar una regla, menú con **Duplicar regla** (copia justo debajo, con id nuevo y alias « (copia)»).

### Actualizado
- `OfferLogger` pasa a CSV (`pichix_offers_log.csv`) con estación, $/h, duración y trazas de tiempo.

---

## v0.1.20 (Mayo 2026)

### Corregido
- **Primer plano**: con «Solo con Flex en primer plano» activo, el motor (scroll, grabber, Refresh, return) se detiene al salir de Flex; cancela scroll pendiente.
- **Config**: switches y toggles conservan scroll y foco (no salta a otra sección al pulsar una opción).

### Actualizado
- Detección de Flex al frente: ventana activa, ventanas `isActive` y eventos `WINDOW_STATE_CHANGED` (por si Flex no notifica el foco).

---

## v0.1.19 (Mayo 2026)

### Añadido
- **Scroll automático** (Config → Clics): gestos aleatorios dentro de la zona del `list_recycler` (principio MakiX). Al llegar al final de la lista sube; al llegar arriba baja de nuevo.

### Actualizado
- Sustituido «Sin scroll» por «Scroll automático en la lista» (migración invierte el flag anterior).

---

## v0.1.18 (Mayo 2026)

### Actualizado
- **Refresh y scroll** salen de Tarifas → están en **Config → Clics del bot** (independientes de tarifa clásica o detallado).
- Dos opciones: «Pulsar Refresh cada ciclo» y «Sin scroll en la lista».
- El grabber (reglas + tomar bloques) funciona igual con cualquier modo de tarifa.

---

## v0.1.17 (Mayo 2026)

### Corregido
- **Solo refresh** ya no impide tomar bloques: tras Refresh el grabber evalúa ofertas (antes hacía `return` y nunca grababa).
- Por defecto «Solo refresh» desactivado (migración automática).
- Clic en oferta: sube desde `offer_pay` hasta `card` (ids `com.amazon.flex.rabbit`).
- Reglas detalladas: $/h usa `durationHours` de la tarjeta.
- Avisos en observador si reglas están en modo Clásico, lista vacía o ninguna oferta cumple.

---

## v0.1.16 (Mayo 2026)

### Añadido
- Config → **Aceptar automáticamente**: abre tarjeta de oferta, en Offer Details pulsa Schedule; si está off o modo simulación, solo abre detalle.
- Tras tomar/revisar un bloque el bot **pausa siempre** una vez.

### Corregido
- Clic en oferta usa `card` de la lista (no buscaba Schedule en la lista).

---

## v0.1.15 (Mayo 2026)

### Corregido
- Lista de ofertas Rabbit: estación desde `offer_station` (antes usaba `left_secondary_label` = duración).
- $/h con duración «3 hr 30 min» / «4 hr» desde `left_secondary_label`.
- Clic Refresh: prioriza `primaryButton` del footer Flex.
- Logcat: sin líneas duplicadas (archivo UI separado de Log.i).

---

## v0.1.14 (Mayo 2026)

### Actualizado
- Log UI: volcado **sin throttle** en cada clic Refresh (antes + 450 ms después), con `TEXTO_PANTALLA` y todos los nodos (clase, bounds, text, desc).
- Lectura de pantalla incluye `contentDescription` y se repite tras Refresh aunque la UI no cambie visualmente.

---

## v0.1.13 (Mayo 2026)

### Corregido
- Log UI Flex en Logcat: líneas en nivel **Info** (tag `PichiXDebug`) y volcado también en cada tick del bot con debug activo.

### Actualizado
- Textos Config: qué filtros afectan al motor vs alertas; «solo primer plano» marcado como reservado.

---

## v0.1.12 (Mayo 2026)

### Corregido
- **Regresión v0.1.8+:** el motor vuelve al comportamiento de **v0.1.7** (`rootInActiveWindow`, sin bloqueo por «solo primer plano»).
- Eliminado `FlexWindowRoots` (rompía lectura/clic en muchos móviles).
- Filtro de texto en pantalla para Refresh: el motor usa siempre Contiene + ignora mayúsculas (los toggles de Config siguen para alertas; el motor no se queda mudo).
- Clic en botón Refresh: exacto o parcial, siempre sin distinguir mayúsculas.
- Migración: desactiva «Solo con Flex en primer plano» guardado en `true` (ese filtro bloqueaba el bucle).

---

## v0.1.11 (Mayo 2026)

### Corregido
- Motor bloqueado: `isActive` en ventanas Flex falla en varios móviles; ahora se busca ventana activa → con foco → cualquier ventana Flex.
- `flexRoot()` ya no depende del switch «solo primer plano» (solo filtra *si* actuar, no *cómo* leer el árbol).
- Overlay sobre Flex: no se confunde con «usuario en PichiX» si Flex sigue en `windows`.
- Clic Refresh: si modo Exacto no encuentra el botón, reintenta como Contiene.
- Aviso «Esperando Flex en primer plano…» si el tick se omite por foreground.

---

## v0.1.10 (Mayo 2026)

### Corregido
- Bot inactivo con **Flex en primer plano** y overlay flotante: ahora lee la ventana activa de Flex (`flagRetrieveInteractiveWindows`), no la de PichiX.
- Modos de coincidencia antiguos (`screen_match_*`) se normalizan a `contains` / `exact`.
- Modo solo Refresh: aviso en observador si el texto de pantalla no coincide (p. ej. mayúsculas).

---

## v0.1.9 (Mayo 2026)

### Actualizado
- Texto de **pantalla de ofertas**: distingue mayúsculas por defecto; opción «Ignorar mayúsculas» y Contiene/Exacto.
- Botón Refresh, Pause by over clicks y **Alertas**: «Ignorar mayúsculas» activado por defecto; Contiene/Exacto configurable.

---

## v0.1.8 (Mayo 2026)

### Añadido
- Log UI/archivo estilo MakiX (`PichiXDebug` en Logcat, `pichix_ui_*.log`, compartir diagnóstico).
- Config: secciones expandibles; coincidencia de pantalla **exacta** o **parte del texto** (sensible a mayúsculas).
- Config: bot solo actúa con **Flex en primer plano**.

### Actualizado
- Return 2 offers: switch Home y Config sincronizados en tiempo real.
- Basic click: intervalo en **segundos** (Smart click muestra solo rango aleatorio).

---

## v0.1.7 (Mayo 2026)

### Añadido
- **Config → Clics del bot:** Basic click (intervalo fijo en ms) y Smart click (espera aleatoria entre segundos).
- Texto exacto del botón a pulsar y texto que debe aparecer en pantalla antes de hacer clic.

### Actualizado
- **Home:** solo interruptor Return 2 offers (sin botón «ejecutar ahora»).
- Alertas: una sola regla suena por notificación (la primera que coincida).

---

## v0.1.6 (Mayo 2026)

### Añadido
- **Alertas:** varios textos por regla (líneas o comas); modo **Cualquiera** (OR) o **Todas** (AND).
- **Alertas:** sonido desde archivo de audio del dispositivo (carpetas / almacenamiento), además del selector de tonos.
- **Config → Pause by over clicks:** pausa el bot al detectar notificación con texto configurado; sonidos al pausar/reanudar; minutos hasta reanudar automáticamente.
- **Config → Return 2 offers:** interruptor para macro `return2offers` (2× Atrás fuera de la lista de ofertas).
- **Home → accesos rápidos:** interruptor Return 2 offers (auto) y botón para ejecutarlo manualmente.

### Actualizado
- Una regla puede vigilar varios textos (OR/AND); por notificación solo suena **una** regla (la primera que coincida).
- Reglas antiguas con un solo `matchText` se migran al nuevo formato `matchTexts`.

### Corregido
- Crash `ArrayIndexOutOfBoundsException` en indicadores de pestaña sucia tras quitar **Filtros** (sidebar de 7 pestañas).

---

## v0.1.5 (Mayo 2026)

### Añadido
- Pestaña **Tarifas → Reglas** (modo detallado), editor de reglas y duración en formato h.min.
- Colores modo noche para editor de reglas Flex.

### Corregido
- Bucle de índices del sidebar (`refreshDirtyIndicators`) al usar **Reglas** en Tarifas.

---

## v0.1.1 (Mayo 2026)

### Añadido
- Versión automática estilo MakiX (`version.properties` + Gradle).
- Pestaña **Alertas:** reglas por texto de notificación Flex (sonido, repeticiones).
- Repositorio GitHub `zilongsys/PichiX`.

### Eliminado
- Pestaña **Filtros** (criterios integrados en **Tarifas**).
