# OURMEAL | TEMA CLARO, NAVEGACION INFERIOR Y REORDENADO SUAVE

> especificación para que un agente implemente tres mejoras en una sola sesión, sin pedir más decisiones. el documento es autónomo: el contexto necesario está aquí o en las rutas que cita.

## ESTADO DEL DOCUMENTO

| campo | valor |
|---|---|
| estado | implementada el 2026-12-25, sin commit; decisiones confirmadas por el mantenedor el mismo día |
| ámbito | aplicación android en `android-app/` |
| punto de partida | `main` en `2f6bf00` **más los cambios sin commit** del rediseño del 2026-12-25 |
| origen | dudas de `.docs/agent-docs/ui-ux-audit.md` |

> [!IMPORTANT]
> comprueba `git status` antes de empezar. si el rediseño aún no tiene commit, el árbol contiene trabajo que no es tuyo: no lo descartes, no uses `git stash`, `git checkout` ni `git reset`, y edita encima. si no encuentras `res/layout/view_week_bar.xml`, el rediseño no está en tu copia: detente y avisa.

## DESVIACIONES Y RESULTADO

- **bordes solo en claro:** se añaden `brand_outline` (`#9C420F`) y `list_card_outline` (`#747B6C`), transparentes en oscuro.
- **`OurmealApplication.kt`:** se elimina, porque se quedaba sin función.
- **filas que entran por el borde:** se deslizan con las demás; por defecto aparecían tarde.
- **recorrido aprendido:** se guarda junto con el marcado, porque al salir enseguida se perdía.
- **`DataManager.addList()`:** crear o restaurar una lista ya no reescribe el fichero con una copia en memoria.
- **barra:** sus textos crecen con la letra, que material deja fija, y el primer dibujo espera a que esté medida para que no parpadee.
- **títulos en horizontal:** `Mis listas` y `Compras recientes` admiten dos líneas, porque con la letra al 200 % se cortaban junto al carril.

**sin verificar:** talkback real (solo foco y nombres accesibles mediante pruebas), android 14 y 15, un teléfono físico y la actualización desde la beta publicada. el resultado de las pruebas está en `.docs/agent-docs/ui-ux-audit.md`.

## DECISIONES TOMADAS

no las reabras durante la implementación.

| tema | decisión |
|---|---|
| tema claro | se añade uno claro. la aplicación sigue el tema del sistema, sin selector propio. ampliado después: `Ajustes` permite elegir claro u oscuro |
| navegación | barra inferior con `Menú`, `Listas` y `Compras`; carril lateral en ventanas anchas |
| color dinámico | no se usa. la paleta de la marca se conserva en los dos temas |
| reordenar al marcar | espera breve y desplazamiento animado. cambiado después: la espera se retiró y el producto se mueve al momento |
| funciones nuevas | ninguna más: ni vista de siete días, ni mover platos, ni autocompletar productos, ni dos paneles en tableta vertical |

la aplicación gusta como está. fuera de estos tres bloques, el tema oscuro debe verse igual que ahora y ningún texto, flujo o tamaño cambia salvo donde se indica.

## COMO TRABAJAR

1. lee `agents.md`, `PRODUCT.md`, `.docs/guidelines/markdown-guidelines.md` y `.docs/skills/impeccable/SKILL.md`.
2. ejecuta las comprobaciones de [verificación](#verificacion) antes de tocar nada y guarda capturas de las seis pantallas como referencia.
3. implementa los bloques en este orden y verifica cada uno antes de seguir:
   1. [reordenado suave](#bloque-1-reordenado-suave): es pequeño y aislado.
   2. [tema claro](#bloque-2-tema-claro): deja listos los colores que usará la barra.
   3. [navegación](#bloque-3-navegacion).
4. termina con la [documentación](#documentacion) y la verificación completa.

límites:

- no se pierde ningún dato: no cambies los ficheros json, el `applicationId` (`app.ourmeat`, escrito así) ni la firma.
- no añadas dependencias: material 1.12.0 ya incluye la barra, el carril y los temas día y noche.
- no hagas commit, push ni pull request si no se te pide.
- lo que no puedas comprobar se anota como **sin verificar**, con el motivo.

## BLOQUE 1. REORDENADO SUAVE

### PROBLEMA

con `Seguir mi recorrido` activo, `setCompleted()` en `ListDetailActivity.kt` llama a `submitKeepingScroll()` y el producto marcado baja al instante. otro ocupa su sitio bajo el dedo y es fácil marcarlo por error.

### COMPORTAMIENTO

1. al tocar, **la respuesta es inmediata**: casilla, tachado, vibración, tarjeta de progreso y guardado, como ahora.
2. la fila **se queda en su sitio 800 ms**. cada nuevo marcado o desmarcado reinicia la espera, de modo que nada se mueve mientras la persona sigue tocando.
3. pasada la espera, todas las filas pendientes de mover se deslizan a la vez en 250 ms, con desaceleración.
4. si en ese momento hay un dedo en la lista o se está desplazando, el movimiento espera a que termine.
5. desmarcar funciona igual: el producto vuelve a su lugar tras la espera.
6. con `Seguir mi recorrido` desactivado no hay nada que reordenar y no debe haber ningún movimiento.

### DISEÑO TECNICO

- `displayedItems(list)` sigue dando el **orden definitivo**. lo usan compartir, la búsqueda de duplicados y el resto de operaciones: no lo cambies.
- añade el orden retenido, por ejemplo `heldOrder: List<Long>?`. al marcar, si es nulo, toma los ids que hay en pantalla; se envían al adaptador los productos con su estado nuevo, pero en ese orden.
- un único `Job` hace la espera. al marcar otra vez se cancela y se crea de nuevo. al terminar, borra `heldOrder` y llama a `submitKeepingScroll()`.
- **cualquier otra operación asienta el orden antes de actuar**: añadir, eliminar, deshacer, renombrar, cambiar el precio, las acciones de la lista, el interruptor del recorrido y una recarga. cancela el trabajo y usa `displayedItems()`. reúnelo en una sola función para no repetirlo en cada llamada a `adapter.submitList()`.
- si falla el guardado, el código actual revierte solo ese marcado. conserva esa lógica y respeta el orden retenido si sigue vigente.
- la espera nunca retrasa `writeList()`, `learnRoute()` ni `purchases.marked()`: el recorrido se aprende con la hora del toque.
- en `onStop()` asienta sin animar. tras un giro la lista se carga ya ordenada; no hay que guardar `heldOrder`.
- en el `DefaultItemAnimator` de `recyclerViewItems` usa `moveDuration = 250` y `supportsChangeAnimations = false`, para que el cambio de estado no parpadee.
- `submitKeepingScroll()` conserva el desplazamiento: comprueba que la animación se ve con la lista al principio, a la mitad y al final.

### ACCESIBILIDAD

- con las animaciones del sistema desactivadas se mantiene la espera y el cambio es directo.
- `keepKeyboardPlace()` se ejecuta ahora cuando la fila se mueve, no al marcar. mantén su comportamiento: el foco se queda en la misma posición.
- con talkback, el foco tampoco debe seguir al producto hasta el final de la lista.

### CRITERIOS DE ACEPTACION

- [ ] tres toques rápidos marcan los tres productos tocados, no se mueve nada entre ellos y los tres quedan guardados.
- [ ] tras 800 ms sin tocar, las filas bajan deslizándose, sin parpadeo ni salto del desplazamiento.
- [ ] marcar y salir antes de los 800 ms conserva el marcado y el recorrido aprendido.
- [ ] marcar y, antes de la espera, eliminar o añadir otro producto deja la lista en el orden correcto.
- [ ] `ShoppingRouteOrderTest.kt` y `QuickListEditingTest.kt` siguen pasando. añade pruebas de la espera, de su reinicio y de otra operación en medio.

## BLOQUE 2. TEMA CLARO

### SITUACION ACTUAL

- `OurmealApplication.kt` fuerza `MODE_NIGHT_YES` y `Base.Theme.Ourmeal` hereda de `Theme.Material3.Dark.NoActionBar`.
- `res/values/colors.xml` solo tiene valores oscuros y **varios colores cumplen dos papeles** que en claro se separan: `canvas` es fondo y también texto sobre naranja; `brand` es relleno y también texto; `sage` es relleno y también texto; `cream` es la tarjeta de lista, un botón y la imagen compartida.

cambiar solo los valores rompería la interfaz: el naranja como texto sobre blanco da 2,27:1. primero hay que separar los papeles.

### PASO 1. SEPARAR LOS PAPELES SIN CAMBIAR NADA

crea estos colores con su valor oscuro y sustituye los usos. al acabar, el tema oscuro debe ser **idéntico píxel a píxel**, salvo reloj y batería.

| color nuevo | sustituye a | en |
|---|---|---|
| `on_brand` | `canvas` | `color/button_primary_text.xml`, `color/focus_ring_on_brand.xml` y las fichas de día en `MainActivity.updateChipStates()` |
| `brand_text` | `brand` | todo naranja que sea **texto, icono, borde, foco, casilla o indicador**: estilos de texto y botón de `themes.xml`, `color/*.xml` salvo `button_primary_background.xml`, `drawable/ic_*.xml` salvo `ic_share_check_done.xml`, `bg_menu_field.xml`, `bg_day_chip_today.xml`, `view_loading.xml`, `ScreenUi.kt` y `MainActivity.kt` |
| `on_brand_text` | `canvas` | `colorOnPrimary` del tema y de `ThemeOverlay.Ourmeal.Calendar` |
| `sage_text` | `sage` | todo salvia que sea texto o punto: contadores y etiquetas de los layouts, estilos de `themes.xml`, `color/checkbox_tint.xml`, puntos de las fichas de día y estado de guardado |
| `icon_soft` | `sage_deep` | `drawable/ic_edit_meal.xml` y estado de guardado en reposo |
| `list_card` | `cream` | `layout/item_list.xml` |

`brand` queda para rellenos (botón principal, ficha del día elegido y punto de la marca), `sage` para rellenos y `sage_deep` para la pista de progreso. en el tema, `colorPrimary` pasa a `brand_text`; `colorPrimaryContainer` sigue siendo `brand` y `colorOnPrimaryContainer` pasa a `on_brand`.

la tabla recoge los usos encontrados el 2026-12-25. confirma con una búsqueda que no queda ninguno en el papel equivocado, también en `res/layout-w600dp-land/`.

### PASO 2. LA PALETA

`res/values/colors.xml` pasa a tener los valores claros y `res/values-night/colors.xml`, los oscuros. los colores que no cambian se quedan solo en `values/`.

| color | oscuro | claro |
|---|---|---|
| `canvas` | `#121212` | `#F6F7F2` |
| `surface` | `#20221D` | `#FFFFFF` |
| `surface_raised` | `#292C25` | `#ECEFE6` |
| `ink` | `#FAFAFA` | `#1B1F18` |
| `muted` | `#B8B8B8` | `#555B4F` |
| `brand` | `#FA9154` | `#FA9154` |
| `brand_pressed` | `#FFAC79` | `#F27E3C` |
| `on_brand` | `#121212` | `#121212` |
| `brand_text` | `#FA9154` | `#9C420F` |
| `on_brand_text` | `#121212` | `#FFFFFF` |
| `sage` | `#C7DAB4` | `#C7DAB4` |
| `sage_text` | `#C7DAB4` | `#46603A` |
| `sage_deep` | `#9AAD8C` | `#9AAD8C` |
| `icon_soft` | `#9AAD8C` | `#5F7352` |
| `list_card` | `#F3F4EF` | `#FFFFFF` |
| `input_border` | `#858A7F` | `#747B6C` |
| `outline` | `#4C5048` | `#C5CABD` |
| `hairline` | `#33FFFFFF` | `#24000000` |
| `error` | `#FFB4AB` | `#B3261E` |

`cream`, `cream_muted`, `cream_deep`, `cream_track` y `dark_ink` no cambian: se usan sobre salvia, crema o blanco.

contraste calculado en claro:

| par | mínimo entre `canvas`, `surface` y `surface_raised` |
|---|---|
| `ink` | 14,38:1 |
| `muted` | 6,03:1 |
| `brand_text` | 5,64:1 |
| `error` | 5,62:1 |
| `sage_text` (solo sobre `canvas` y `surface`) | 6,51:1 |
| `icon_soft` sobre `surface_raised` | 4,45:1, solo iconos |
| `input_border` | 3,77:1, solo bordes |
| `on_brand` sobre `brand` y `brand_pressed` | 6,98:1 |

ajusta un valor solo si una captura muestra un problema, recalcula el contraste y anótalo aquí. mínimos: 4,5:1 en texto y 3:1 en iconos, bordes y foco.

dos zonas claras se distinguen poco del fondo y necesitan un borde **solo en claro**:

- la tarjeta de lista (`list_card` sobre `canvas` da 1,08:1): borde de 1 dp, sin perder el anillo de foco de `focus_ring_on_cream`.
- la ficha del día elegido (`brand` sobre `surface` da 2,27:1): borde de 1 dp en `brand_text`.

usa un color con nombre que en oscuro sea transparente, en vez de duplicar recursos.

### PASO 3. ACTIVARLO

1. `Base.Theme.Ourmeal` hereda de `Theme.Material3.DayNight.NoActionBar`. revisa que los diálogos y el calendario también cambian y que ningún atributo cae en los colores por defecto de material.
2. `android:windowLightStatusBar` y `android:windowLightNavigationBar` pasan a un `bool` con valor por tema.
3. `OurmealApplication.kt` usa `MODE_NIGHT_FOLLOW_SYSTEM`. si la clase queda sin función, elimínala y quítala del manifiesto.
4. en las **cinco** actividades, `SystemBarStyle.dark(...)` pasa a `SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)`.
5. mantén `forceDarkAllowed` en `false` y no llames a `DynamicColors`.
6. la pantalla de arranque sigue a `canvas`. el icono del lanzador no cambia; comprueba que su fondo oscuro queda bien sobre el arranque claro.

### PASO 4. LO QUE NO ES UNA PANTALLA

- **imágenes compartidas.** deben salir **iguales** con cualquier tema. `renderListCard()` en `ListImage.kt` ya crea un contexto propio: añade `uiMode` con `UI_MODE_NIGHT_YES`. `renderMenuCard()` en `Sharing.kt` usa el de la actividad: dale uno igual en `uiMode`, sin cambiar su densidad ni su escala de letra.
- **widget.** el lanzador lo dibuja con el tema del sistema, y `showDish()` en `TodayMenuWidget.kt` fija un color ya resuelto con `setTextColor()`. sustitúyelo por `RemoteViews.setColor(id, "setTextColor", R.color.…)`, disponible desde api 31, para que cambie sin esperar a la siguiente actualización.

### CRITERIOS DE ACEPTACION

- [ ] el tema oscuro coincide con las capturas de referencia.
- [ ] cambiar el tema del sistema con la aplicación abierta la actualiza sin perder el plato que se escribe, un formulario a medias, la semana ni el día elegido.
- [ ] en claro se han revisado las seis pantallas, los formularios con y sin error, las confirmaciones, el calendario, los menús emergentes, las snackbars, la carga, el vacío, el error, los botones deshabilitados y el foco de teclado.
- [ ] los iconos de las barras del sistema se leen en los dos temas.
- [ ] las imágenes compartidas son iguales en los dos temas y el widget cambia con el sistema.
- [ ] `CreationFormTest.appUsesItsDarkThemeIndependentlyOfDeviceSetting` se sustituye por una prueba de que la aplicación sigue al sistema, en claro y en oscuro. restaura el modo del dispositivo al terminar.

## BLOQUE 3. NAVEGACION

### COMPORTAMIENTO

- tres secciones, siempre en este orden y con texto visible: `Menú` (`ic_calendar`), `Listas` (`ic_basket`) y `Compras` (`ic_history`).
- la barra aparece **solo** en `MainActivity`, `ListActivity` y `PurchaseHistoryActivity`. el detalle de lista y preparar la compra no la llevan: son tareas con su propia barra de acciones y conservan su botón de volver.
- tocar otra sección cambia al momento, **sin animación de pantalla ni parpadeo de la barra**. tocar la actual sube al principio de su contenido.
- atrás desde `Listas` o `Compras` vuelve a `Menú`; desde `Menú` sale de la aplicación. el gesto predictivo sigue funcionando.
- `Menú` conserva la semana, el día y el texto al ir y volver.
- con el teclado abierto la barra se oculta, para dejar sitio al campo.

### DISEÑO TECNICO

**decisión tomada: se mantienen las actividades.** pasar a una sola actividad con fragmentos obligaría a reescribir las pantallas y sus pruebas, con riesgo para los datos y sin ventaja visible para la persona.

- la pila es siempre `MainActivity` o `MainActivity` más una sección. de `Menú` a otra: `startActivity()`. entre `Listas` y `Compras`: `startActivity()` y `finish()` de la actual. a `Menú`: `finish()`. así atrás funciona sin código propio.
- quita la animación solo al tocar la barra: `ActivityOptions.makeCustomAnimation(this, 0, 0)` al abrir y `overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)` justo antes de `finish()`. no la quites en `onCreate()`, porque anularía el gesto de atrás.
- ignora un segundo toque mientras se cambia de sección.
- crea `MainNavigation.kt` con una función que envuelva el contenido de cada pantalla y añada `BottomNavigationView` abajo o `NavigationRailView` al inicio. evita copiar la barra en cada layout y en su variante de `layout-w600dp-land/`.
- elige con un `bool` de recursos: carril desde 600 dp de ancho (`values-w600dp/`), barra por debajo. un móvil en horizontal usa el carril y no pierde altura.
- si se crea una de las secciones con una pila restaurada por el sistema, marca la sección correcta.

**guardados: corrige esto antes de añadir la barra.** `ListActivity.kt` y `PurchaseHistoryActivity.kt` escriben con `withContext(Dispatchers.IO)` dentro de `lifecycleScope`. al cerrar la pantalla justo después de tocar, la escritura puede cancelarse antes de empezar. usa `NonCancellable + Dispatchers.IO` en todas sus escrituras, como ya hace `MenuShoppingActivity.kt`. las lecturas no lo necesitan.

**márgenes.** `applyScreenInsets()` reserva hoy el borde inferior y centra según el ancho total de la ventana. con la barra visible, el margen inferior es de la barra y no se suma dos veces; con el carril, el ancho disponible es el de la ventana menos el carril. las pantallas sin barra no cambian.

**snackbars.** quedan por encima de la barra y, en mis listas, del botón `Nueva lista`.

### CAMBIOS EN LAS PANTALLAS

se retiran los enlaces que la barra sustituye, también en `layout-w600dp-land/`, con sus textos si quedan sin uso:

| pantalla | se retira | se conserva |
|---|---|---|
| menú | `btnOpenLists` | la marca, el titular y todo lo demás |
| mis listas | `btnBackToMain` y `btnOpenPurchases` | titular, contador y `btnAddList` |
| mis compras | `btnBackToLists` | titular y tarjetas |

`back_to_menu`, `back_to_lists` y `purchases_open` se siguen usando en el detalle y en preparar la compra. el estado vacío de mis compras tiene una acción `Volver a mis listas`: debe llevar a la sección `Listas`, no cerrar la pantalla sin más.

### ASPECTO

- fondo `surface`, con una línea superior `hairline` y sin sombra.
- sección activa: icono y texto en `brand_text` sobre un indicador `surface_raised`. inactivas: `muted`.
- texto con el estilo `TextAppearance.Ourmeal.*` que corresponda, nunca menor de 12 sp, y sin cortarse con la letra al 200 %.
- cada destino mide al menos 48 dp y muestra foco de teclado.
- la barra resta unos 80 dp de alto. en ventanas de menos de 480 dp de alto usa una más baja, sin reducir la zona táctil.

### CRITERIOS DE ACEPTACION

- [ ] a 411 × 891 dp, la comida y la cena de hoy siguen visibles al abrir, sin desplazarse.
- [ ] se llega a cualquiera de las tres secciones con un toque desde las otras dos.
- [ ] diez cambios rápidos entre secciones no apilan pantallas ni fallan.
- [ ] crear, renombrar o borrar una lista y cambiar de sección al instante conserva el cambio. lo mismo al borrar una compra.
- [ ] escribir un plato y cambiar de sección lo guarda.
- [ ] el widget abre `Menú` en hoy desde cualquier pantalla.
- [ ] `Repetir esta compra` abre la lista y atrás vuelve a `Compras`.
- [ ] talkback anuncia nombre, posición y estado de cada sección.
- [ ] una prueba instrumentada nueva cubre los cambios de sección, atrás y los guardados al salir.

## VERIFICACION

desde `android-app/`:

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
git diff --check
```

- referencia al escribir este documento: 123 pruebas unitarias y 61 instrumentadas correctas. lint solo avisaba de versiones (`AndroidGradlePluginVersion`, `GradleDependency` y `OldTargetApi`).
- `ListReuseFlowTest.removingBoughtAsksFirstAndUndoPutsThemBackInPlace` falló una vez de forma aislada. si vuelve a fallar, repítela antes de atribuirla a tus cambios.
- si hay varios emuladores, fija el tuyo con `ANDROID_SERIAL` y no pares los que no hayas iniciado.
- usa datos desechables, nunca los de un teléfono personal.

comprueba con capturas, **en claro y en oscuro**:

| caso | valores |
|---|---|
| anchos | 320, 360 y 411 dp |
| letra | 100 %, 130 % y 200 % |
| ventanas | móvil en horizontal, tableta en las dos orientaciones y 411 × 480 dp |
| sistema | gestos y tres botones; animaciones activadas y desactivadas |
| teclado | campos del menú, formularios y `Añadir ingrediente` |
| datos | sin datos, semana completa y lista de 100 productos |

por último, instala sobre la versión anterior con datos y confirma que `user_lists.json` y `meal_plans.json` no cambian.

## DOCUMENTACION

- `changelog.md`: entradas en `### CASTELLANO` y `### ENGLISH`, bajo `## SIN PUBLICAR / UNRELEASED`.
- `agents.md`: la sección `ONE DARK THEME`, la mención a `forced dark mode`, la estructura de ficheros, la lista de pruebas y las funciones que describen cómo se abre `Mis compras`.
- `.docs/info-project/informacion-tecnica.md`: tema, recursos y navegación.
- `.docs/info-project/informacion-ayuda.md`: cómo llegar a mis listas y mis compras.
- `.docs/agent-docs/ui-ux-audit.md`: pasa estos temas a hecho, con la forma de verificarlos, y actualiza el inventario.
- este documento: cambia su estado a implementada, con la fecha y las desviaciones.

## ENTREGA

resume en castellano qué ha cambiado, muestra el antes y el después de menú, listas y detalle en los dos temas, da el resultado de las pruebas y enumera lo que quede sin verificar.
