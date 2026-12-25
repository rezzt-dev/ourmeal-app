# OURMEAL | INFORMACION TECNICA

> especificaciones del entorno de desarrollo, las dependencias y la arquitectura de la aplicación android ourmeal, verificadas en el código del proyecto `android-app/`.

## PILA TECNOLOGICA

- **lenguaje**: kotlin `1.9.0` en todo el código fuente, con corrutinas para leer y escribir datos fuera del hilo principal.
- **plataforma**: android nativo.
- **construcción**: gradle `8.7` con kotlin dsl (ficheros `.gradle.kts`), android gradle plugin `8.6.0` y catálogo de versiones en `gradle/libs.versions.toml`.

## CONFIGURACION DE COMPILACION

configuración del módulo en `android-app/app/build.gradle.kts`:

| parámetro | valor | implicación |
|---|---|---|
| `namespace` y `applicationId` | `app.ourmeat` | identificador de la aplicación instalada; el código kotlin vive en el paquete `ourmeal.app` |
| `minSdk` | 34 | requiere android 14 o superior |
| `compileSdk` y `targetSdk` | 35 | compila y se prueba contra android 15 |
| `sourceCompatibility`, `targetCompatibility` y `jvmTarget` | java 17 | bytecode de java 17 |
| `viewBinding` | activado | acceso tipado a las vistas xml |
| `isMinifyEnabled` en `release` | `false` | la versión de publicación no se ofusca ni se reduce |

## DEPENDENCIAS

dependencias declaradas en `android-app/app/build.gradle.kts`:

| dependencia | uso |
|---|---|
| `androidx.core:core-ktx` | extensiones de kotlin para android |
| `androidx.appcompat:appcompat` | compatibilidad de actividades y temas claro y oscuro |
| `com.google.android.material:material` | componentes material 3: botones, tarjetas, campos, diálogos, snackbars y calendario |
| `androidx.activity:activity` | modo de pantalla completa (`enableEdgeToEdge`) |
| `androidx.lifecycle:lifecycle-runtime-ktx` | `lifecycleScope` para las corrutinas de cada pantalla |
| `com.google.code.gson:gson` | serialización json de los datos guardados |
| `junit:junit` | pruebas unitarias |
| `androidx.test.ext:junit` y `androidx.test.espresso:espresso-core` | pruebas instrumentadas |

`gradle/libs.versions.toml` también define `androidx-constraintlayout`, `androidx-material3-android` y `androidx-material3-desktop`, pero el módulo no los usa.

## ARQUITECTURA Y PAQUETES

el código de `app/src/main/java/ourmeal/app/` sigue una separación sencilla de tipo modelo-vista-controlador:

- **`model/`**: entidades y lógica pura, sin dependencias de android. `UserList`, `ListItem` y `AppData` para las listas; `WeeklyMeals` y `Meal` para el menú; `WeekUtils` para las semanas iso; `normalizeName()` para limpiar nombres y `matchKey()` para compararlos sin mayúsculas ni acentos; `DishHistory`, `MealSlot` y `SuggestionSettings` para las sugerencias de platos y el aviso de repeticiones; `MenuDish`, `DishMemory`, `ShoppingDraft` y `ShoppingMerge` para preparar la compra desde el menú; `ShoppingRoute` para aprender el recorrido de compra y ordenar los productos según él; `ItemPrice` para leer, escribir, recordar y sumar precios en céntimos; `PurchaseHistory` para los viajes a la tienda, y `TodayMenu` para los platos de un día concreto.
- **`controller/`**: persistencia y adaptadores. `DataManager` guarda las listas, `MealDataManager` guarda el menú, `DishSuggestionManager` guarda los platos que no se deben sugerir, `DishMemoryManager` guarda los ingredientes recordados de cada plato, `ShoppingRouteManager` guarda el recorrido de compra aprendido, `PurchaseHistoryManager` guarda el historial de compras y `ProductPriceManager` los precios recordados, ambos sobre `JsonDocument`, que agrupa la lectura segura y la escritura atómica de un fichero json. `ItemAdapter`, `ListAdapter` y `PurchaseTripAdapter` pintan las listas y las compras con `DiffUtil` e identificadores estables.
- **pantallas**:
  - `MainActivity`: menú semanal, punto de entrada de la aplicación. `MealSuggestions` pinta la fila de sugerencias y el aviso de repetición de cada franja.
  - `MenuShoppingActivity`: preparación de la compra a partir de los platos de una semana.
  - `ListActivity`: listas de la compra.
  - `ListDetailActivity`: productos de una lista, ordenados según el recorrido de compra cuando el usuario lo sigue, con su precio y el total estimado. `PurchaseLog` registra en el historial lo que se marca y `PriceForm.kt` abre el formulario de precio.
  - `MainNavigation`: barra inferior, o carril lateral desde 600 dp de ancho, que comparten `MainActivity`, `ListActivity` y `PurchaseHistoryActivity`. la pila es siempre el menú o el menú más una sección.
  - `PurchaseHistoryActivity`: `Mis compras`, el historial de viajes a la tienda con la acción de repetir una compra.
  - `SettingsActivity`: `Ajustes`, con la letra y el tema, las sugerencias y avisos del menú, la pantalla encendida en la compra y el borrado de los datos recordados. se abre desde el engranaje de la cabecera del menú.
  - `TodayMenuWidget`: widget de la pantalla de inicio con el menú de hoy. es un `AppWidgetProvider` no exportado con `RemoteViews` adaptables (`widget_today_menu_compact.xml` y `widget_today_menu_wide.xml`) y estilos propios, porque el lanzador lo dibuja fuera del tema de la aplicación.
- **utilidades de interfaz compartidas**: `OurmealDialogs.kt` (diálogos y formularios de creación), `ScreenUi.kt` (estados de carga, vacío y error), `UiFeedback.kt` (snackbars), `UiMotion.kt` (transiciones que respetan la configuración del sistema) y `ScreenInsets.kt` (márgenes de barras de sistema y teclado).

## INTERFAZ

- vistas xml clásicas, sin jetpack compose.
- view binding en todas las pantallas, sin `findViewById()` salvo en los `ViewHolder` de los adaptadores.
- temas claro y oscuro (`Theme.Ourmeal`, basado en `Theme.Material3.DayNight.NoActionBar`) que siguen al sistema salvo que se elija uno en `Ajustes`, sin color dinámico. la elección se aplica con `UiModeManager.setApplicationNightMode()`, que el sistema conserva también para el arranque; el widget lo dibuja el lanzador y sigue siempre al teléfono. las imágenes compartidas usan siempre la paleta oscura.
- letra normal, en minúsculas o en mayúsculas en toda la aplicación y en el widget. `TextCaseViews.kt` la aplica al dibujar cada texto, sin cambiar lo guardado ni lo que se comparte; todas las pantallas heredan de `OurmealActivity`.
- un producto marcado se guarda y se desliza a su sitio al momento, sin espera.
- colores claros y comunes en `res/values/colors.xml` y oscuros en `res/values-night/colors.xml`, estilos en `res/values/themes.xml` y textos, plurales y descripciones accesibles en `res/values/strings.xml`.
- tipografías variables en `res/font/`: `bricolage_grotesque_display` para titulares, `bricolage_grotesque` para títulos y `source_sans_3` para la interfaz. cada familia xml fija los ejes de peso y tamaño óptico de su fichero `*_variable.ttf`, y los tamaños de la escala viven en `res/values/dimens.xml`, con variantes en `res/values-land/`.
- variantes de dos columnas de todas las pantallas, salvo `Ajustes`, en `res/layout-w600dp-land/`; una ventana horizontal más estrecha usa la de una columna.

## PERSISTENCIA

- los datos se guardan como json en el almacenamiento privado de la aplicación (`filesDir`): `user_lists.json` para las listas, `meal_plans.json` para el menú, `dish_suggestions.json` para los platos ocultos de las sugerencias, `dish_ingredients.json` para los ingredientes recordados de cada plato, `shopping_route.json` para el recorrido de compra aprendido, `purchase_history.json` para las 100 últimas compras, `product_prices.json` para los 500 últimos precios recordados y `app_settings.json` para lo elegido en `Ajustes`. un fichero de ingredientes, recorrido, historial o precios dañado nunca se sobrescribe.
- los precios se guardan como enteros en céntimos (`price_cents` en cada producto de `user_lists.json`, campo opcional que las listas antiguas no tienen) para evitar errores de coma flotante.
- el widget lee `meal_plans.json` con el mismo bloqueo que la aplicación, fuera del hilo principal y sin escribirlo nunca. se redibuja tras cada guardado de la semana actual, al abrir la aplicación, al cambiar la hora, la zona horaria o el idioma, y con una alarma inexacta que no despierta el dispositivo tras la medianoche, así que no necesita el permiso de alarmas exactas.
- cada fichero se escribe con `AtomicFile`, de modo que una interrupción deja la versión anterior o la nueva, nunca un fichero a medias.
- cada gestor serializa sus operaciones con un bloqueo de proceso para que los ciclos de lectura, cambio y escritura sean atómicos entre pantallas.
- las lecturas y escrituras se hacen en `Dispatchers.IO`, también el guardado automático del menú. las escrituras de listas y compras terminan aunque se cierre la pantalla (`NonCancellable`).
- la copia de seguridad automática de android está activa (`android:allowBackup="true"`) con las reglas por defecto.

## PRUEBAS

- **unitarias** (`app/src/test/java/ourmeal/app/`): progreso de listas, días de la semana, normalización de nombres, cálculo de semanas iso y, para preparar la compra, agrupación de platos, memoria de ingredientes, borrador de la pantalla y fusión de productos sin duplicados; para el recorrido de compra, aprendizaje por viajes, descarte de marcados rápidos en casa, orden de los productos y saneado del fichero (`ShoppingRouteTest`); lectura, formato, memoria y total de precios (`ItemPriceTest`), viajes del historial de compras (`PurchaseHistoryTest`) y menú de un día (`TodayMenuTest`).
- **instrumentadas** (`app/src/androidTest/java/ourmeal/app/`): contexto de la aplicación, formularios de creación, tema del sistema (`SystemThemeTest`), tema elegido en los ajustes (`ThemeSettingsTest`), resto de ajustes (`AppSettingsFlowTest`), cambios de sección (`MainNavigationTest`), orden al marcar productos (`MarkedOrderTest`), el recorrido completo de preparar la compra (`MenuShoppingTest`), el orden de una lista según el recorrido aprendido (`ShoppingRouteOrderTest`), los precios de una lista (`ItemPriceFlowTest`), el historial de compras (`PurchaseHistoryFlowTest`) y la apertura del menú desde el widget (`TodayMenuWidgetTest`). el dibujo del widget en un lanzador real se comprueba a mano. las pruebas que abren pantallas con datos (`CreationFormTest`, `MenuShoppingTest`, `ShoppingRouteOrderTest`) usan la regla `AppDataSandbox` para no leer ni sobrescribir los datos reales del dispositivo.
