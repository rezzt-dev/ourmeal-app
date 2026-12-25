# AUDITORIA UI/UX DE OURMEAL

cuaderno de seguimiento del pulido visual y de experiencia de la aplicación android (`android-app/`). lo mantiene cada agente o persona que toque la interfaz: lo pendiente, lo dudoso y lo resuelto viven aquí, no en la memoria de quien trabaja.

## RESUMEN

- **última revisión:** 2026-12-25.
- **tecnología:** kotlin con vistas xml, view binding y material 3; `minSdk` 34, `targetSdk` 35. no se ha migrado nada, ni se han añadido dependencias, ni se ha cambiado el formato de los datos, el `applicationId` o la firma.
- **alcance:** las seis pantallas y sus formularios, con datos desechables en un emulador con android api 37.
- **estado general:** los flujos principales funcionan sin pérdidas de datos conocidas. las tres mejoras aprobadas están hechas; quedan las comprobaciones de [pendiente](#pendiente).
- **guía aplicada:** `.docs/skills/impeccable/`. la ruta `.docs/agent-skills/` citada en la petición no existe; su equivalente es `.docs/skills/`.

### RECORRIDOS

| recorrido | antes | ahora |
| --- | --- | --- |
| ver la cena de hoy al abrir (411 dp) | había que desplazarse | visible sin tocar nada |
| pasar de la comida a la cena | la tecla del teclado insertaba una línea | la tecla «siguiente» pasa a la cena |
| añadir varios productos | el formulario se cerraba tras cada uno | un toque para abrir y la tecla «siguiente» entre productos |
| crear una lista y empezar a llenarla | volvía a mis listas y había que abrirla | se abre sola |
| marcar tres productos seguidos | solo se guardaba uno | se guardan los tres |
| eliminar un producto | papelera y confirmación | `⋮`, `Eliminar` y `Deshacer` disponible |
| cambiar un nombre | pulsación larga, sin pista visible | `⋮` y `Cambiar nombre`; la pulsación larga sigue |
| volver a la semana actual | botón de hoy | igual, `Volver a hoy` solo en otra semana |
| ir del menú a mis compras | dos toques, pasando por mis listas | un toque en la barra |

### INVENTARIO

| pantalla o componente | fichero principal | estado |
| --- | --- | --- |
| menú semanal | `layout/activity_main.xml`, `layout/view_week_bar.xml`, `layout/view_week_menu.xml` | pulido |
| selector de días | `layout/day_selector_chip.xml` | pulido |
| sugerencias y aviso de repetición | `MealSuggestions.kt` | pulido |
| copiar o vaciar | `MainActivity.kt` | sin verificar visualmente; lo cubre `MenuToolsTest.kt` |
| selector de fecha | `ThemeOverlay.Ourmeal.Calendar` | pulido en los dos temas |
| mis listas | `layout/activity_list.xml`, `layout/item_list.xml` | pulido |
| detalle de lista | `layout/activity_list_detail.xml`, `layout/item_list_item.xml` | pulido |
| recorrido de compra | `layout/view_route_order.xml` | pulido |
| preparar la compra | `layout/activity_menu_shopping.xml` | pulido |
| mis compras | `layout/activity_purchase_history.xml`, `layout/item_purchase_trip.xml` | pulido |
| formularios de nombre y de precio | `OurmealDialogs.kt`, `PriceForm.kt` | pulido, también en horizontal con teclado |
| confirmaciones | `ThemeOverlay.Ourmeal.DestructiveDialog` | pulido |
| menús emergentes | `themes.xml` | pulido |
| carga, vacío y error | `layout/view_loading.xml`, `layout/view_state_panel.xml` | pulido en los dos temas |
| compartir como texto | `Sharing.kt`, `ListDetailActivity.kt` | pulido |
| compartir como imagen | `ListImage.kt`, `layout/view_menu_share_card.xml` | igual en los dos temas; solo cubierto por pruebas |
| widget `Menú de hoy` | `TodayMenuWidget.kt` | verificado en el lanzador, tamaño ancho, en los dos temas |
| icono y arranque | `mipmap-*`, `themes.xml` | icono sin cambios; arranque claro verificado |
| tema claro | `values/colors.xml`, `values-night/colors.xml` | pulido |
| ajustes | `layout/activity_settings.xml`, `SettingsActivity.kt`, `TextCaseViews.kt` | ampliado con letra, menú, compra y datos recordados |
| barra y carril de secciones | `MainNavigation.kt` | pulido |

## PENDIENTE

### ALTA

no hay nada conocido con esta prioridad.

### MEDIA

- **talkback real, sin verificar.** se han revisado nombres accesibles y regiones vivas en el código y en el árbol de accesibilidad, pero nadie ha recorrido la aplicación con el lector.
- **android 14 y 15, sin verificar.** solo había imágenes de emulador más recientes, así que falta probar el `minSdk` 34 y la versión objetivo.
- **actualizar desde la beta publicada, sin verificar.** la actualización se probó con el apk compilado antes de estos cambios y la misma firma de depuración, no con el apk que tienen los usuarios.

- **el teclado tapa el plato en el móvil en horizontal.** al escribir en el menú solo queda a la vista la cabecera del día. ya ocurría antes de añadir el carril.
- **prueba intermitente en `ListReuseFlowTest`, causa sin encontrar.** a veces falla con «activity has been destroyed already» al abrir la pantalla: antes en `removingBoughtAsksFirstAndUndoPutsThemBackInPlace` y el 2026-12-25 en `uncheckingEverythingTeachesNothingAndCanBeUndone`. después pasó seis veces seguidas y en la suite final.

### BAJA

- **recorte de cámara físico, sin verificar.** se respetan los márgenes del sistema, pero no se ha probado con distintos recortes.
- **la semana ocupa dos líneas a 360 dp o menos.** la tarjeta crece y la cena de hoy puede quedar en el borde si los platos tienen nombres largos.
- **vacío y error comparten la misma pastilla salvia.** `view_state_panel.xml` los distingue por el icono y el texto; se podría usar un fondo neutro para el error.

## EN DUDA

sin decisiones abiertas. el mantenedor las resolvió el 2026-12-25:

| tema | decisión |
| --- | --- |
| tema claro | hecho |
| barra inferior con menú, listas y compras | hecho |
| espera y animación al reordenar un producto marcado | la animación se mantiene; la espera se retiró a petición del mantenedor |
| color dinámico | descartado: se conserva la identidad de la marca |
| ver toda la semana, mover un plato, autocompletar productos | descartados por ahora |
| dos paneles en tableta vertical y antetítulos en naranja | se quedan como están |

lo hecho y sus desviaciones se detallan en `.docs/new-features/tema-claro-navegacion-y-reordenado.md`.

## HECHO

### 2026-12-25: TEMA CLARO, NAVEGACION Y REORDENADO

| cambio | motivo | cómo se ha verificado |
| --- | --- | --- |
| los productos marcados esperan 800 ms y se deslizan a su sitio | otro producto ocupaba el hueco bajo el dedo | grabación con toques reales en una lista de 100 y `MarkedOrderTest.kt` |
| tema claro que sigue al sistema | la aplicación era siempre oscura | capturas de las seis pantallas, formularios, vacío y error, y `SystemThemeTest.kt` |
| barra inferior o carril con tres secciones | mis compras quedaba a dos toques | grabación de los cambios, gesto de atrás y `MainNavigationTest.kt` |
| la barra se dibuja ya medida | el indicador faltaba un instante al cambiar de sección | grabación en vertical y en horizontal |

**comprobaciones**

- tema oscuro frente al apk anterior: el detalle es idéntico; menú, listas y compras solo cambian por la cabecera retirada, la barra y el suavizado de bordes (7 niveles de 255 como máximo).
- tamaños en los dos temas: 320, 360 y 411 dp, letra hasta el 200 %, horizontal, tableta y 411 × 480 dp; gestos y tres botones.
- actualización sobre el apk anterior: `user_lists.json`, `meal_plans.json` y `purchase_history.json` idénticos.
- 123 pruebas unitarias y 83 instrumentadas correctas; lint solo avisa de versiones.

![antes, después en oscuro y después en claro](tema-claro-antes-despues.png)

### 2026-12-25

| cambio | motivo | cómo se ha verificado |
| --- | --- | --- |
| los guardados de una lista van en orden y terminan aunque se cierre la pantalla | tres toques seguidos solo guardaban uno | toques simultáneos en el emulador y `QuickListEditingTest.kt` |
| el formulario de productos sigue abierto y la tecla «siguiente» añade | añadir diez productos obligaba a abrirlo diez veces | emulador y `QuickListEditingTest.kt` |
| el campo y los botones comparten fila en ventanas bajas | en horizontal el teclado tapaba el campo y los botones | capturas de añadir y de precio, giro con un borrador y `QuickListEditingTest.kt` |
| las teclas del menú pasan a la cena y terminan | insertaban un salto de línea | emulador y `QuickListEditingTest.kt` |
| menú `⋮` en listas y productos | cambiar el nombre no tenía alternativa visible | emulador |
| borrar un producto no pide confirmación y se puede deshacer | es un cambio pequeño y reversible | emulador y `QuickListEditingTest.kt` |
| la semana ocupa una tarjeta y la cabecera del detalle se desplaza | la cena de hoy y los productos quedaban fuera de la pantalla | capturas a 320, 360 y 411 dp |
| dos puntos por día, llenos o vacíos | no se sabía qué días faltaban sin abrirlos; no depende solo del color | capturas |
| dos columnas solo desde 600 dp de ancho y contenido limitado a 640 dp en vertical | las tabletas estiraban los campos y las ventanas bajas se partían en dos | capturas en tableta, horizontal y 411 × 480 dp |
| la carga solo aparece a partir de 300 ms | parpadeaba | revisión de código |
| escala de espacios, un solo titular y colores de superficie propios | había tamaños sueltos y menús en morado | capturas |
| texto compartido con `☐` y `☑` | `[x]` no se lee bien en mensajería | hoja del sistema con una lista de 15 productos |
| gesto predictivo de atrás | exigido por las versiones recientes | activado en el manifiesto; animación sin verificar |

**comprobaciones**

- actualización sobre el apk anterior: `user_lists.json` y `meal_plans.json` idénticos byte a byte.
- tamaños: 320, 360 y 411 dp, densidad ampliada, letra al 130 % y al 200 %, horizontal, tableta en ambas orientaciones y ventana de 411 × 480 dp con tres botones.
- estados: primera apertura, listas vacías, lista de 100 productos y animaciones desactivadas.
- `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` sin errores, con 123 pruebas unitarias; lint solo avisa de versiones de sdk y dependencias.
- `./gradlew :app:connectedDebugAndroidTest`: 61 de 61. en una pasada anterior falló `removingBoughtAsksFirstAndUndoPutsThemBackInPlace` porque la pantalla ya se había cerrado; no se ha repetido en cuatro ejecuciones, así que parece intermitente.

![menú, listas y detalle antes y después](ui-ux-antes-despues.png)

### 2026-11-23

| fecha | cambio | motivo |
| --- | --- | --- |
| 2026-11-23 | escala de radios con nombre en `res/values/dimens.xml` (`radius_control` 8 dp, `radius_card` 12 dp, `radius_container` 16 dp) aplicada a estilos, fondos y tarjetas; las tarjetas de producto y de plato pasan de 10 a 12 dp y la ficha de día normal de 8 a 12 dp. | había cinco radios sueltos y la misma ficha cambiaba de radio según su estado. |
| 2026-11-23 | margen lateral `screen_gutter` (24 dp en vertical, 32 dp en horizontal) en las ocho pantallas y en las snackbars, desde `UiFeedback.kt`. | las snackbars usaban el margen de material (8 dp) y no se alineaban con el contenido; el estilo no basta porque material lo ignora. |
| 2026-11-23 | `button_outline_stroke` usa `input_border` en reposo. | el contorno de los botones secundarios daba 1,84:1 y el botón de compartir se perdía; ahora comparte contorno con campos y chips (4,5:1). |
| 2026-11-23 | anillo de foco de 2 dp: `focus_ring_on_brand` en botones principales, `focus_ring_on_cream` en botones crema y tarjetas de lista, trazo `ink` en `ripple_day_chip.xml` y `card_outline` en las tarjetas de producto. | con teclado físico el foco solo era una capa de estado al 12 %, casi invisible. verificado con tabulador en el emulador. |
| 2026-11-23 | las flechas de semana pasan de `ImageButton` con `bg_cream.xml` a `MaterialButton` con el nuevo estilo `Widget.Ourmeal.Button.Cream.Icon`; se elimina `bg_cream.xml`. | tenían otro radio que el botón contiguo y su onda sin límites se salía de la forma. |
| 2026-11-23 | `spreadDayChips()` en `MainActivity.kt` da a cada ficha de día un ancho mínimo de un séptimo de la fila. | dejaban un hueco a la derecha. un primer intento con pesos rompía «Dom» en dos líneas con fuente al 200 %; la solución final conserva el desplazamiento horizontal con fuente ampliada. |
| 2026-11-23 | el campo enfocado vuelve a desplazarse cuando el teclado reduce la ventana. | el aviso de repetición y las sugerencias quedaban debajo del teclado. |
| 2026-11-23 | los campos de comida y cena usan `TextAppearance.Ourmeal.BodyLarge` en lugar de atributos sueltos. | duplicaban el estilo, que lint marcaba como recurso sin uso. |
| 2026-11-23 | `ic_edit_meal.xml` pasa al icono de edición de material relleno, en `sage_deep` y a 18 dp. | era el único icono de trazo fino dibujado a mano. |
| 2026-11-23 | los botones de volver usan su texto visible como nombre accesible y `open_calendar` pasa a «Elegir fecha en el calendario»; se elimina el texto `back`. | talkback y el control por voz anunciaban «Volver» o «Elegir semana…» mientras la pantalla decía otra cosa (wcag 2.5.3). |
| 2026-11-23 | el borrado de productos dice «Eliminar producto» y «¿Eliminar «…» de esta lista?». | el diálogo decía «Quitar» y el botón, el icono y la snackbar, «Eliminar». |
| 2026-11-23 | antetítulo del detalle «Lista de la compra» y rango de preparar la compra «Menú de la semana: …». | «Tu compra, en orden» repetía casi literalmente «La compra, en orden»; «Semana del 23 nov – 29 nov» no se leía bien. |
| 2026-11-23 | las snackbars de una frase terminan en punto. | se mezclaban mensajes con y sin punto. los errores de campo siguen sin punto, como en material. |
| 2026-11-23 | el contador de mis listas y de productos y la tarjeta de progreso se ocultan con la lista vacía; se elimina `progress_empty`. | repetían lo que ya explica el panel vacío. |

en aquella revisión pasaron las 27 pruebas instrumentadas que había, y se comprobó el foco con tabulador en el menú.
