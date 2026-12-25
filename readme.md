<div align="center">

<img src=".docs/assets/readme/banner.png" alt="ourmeal: tu semana, sobre la mesa. ilustración del menú semanal con la comida y la cena de un día" width="100%">

# OURMEAL

**el menú de la semana y la lista de la compra, juntos en tu teléfono.**

[![versión 1.0](https://img.shields.io/badge/versión-1.0-FA9154?style=flat-square&labelColor=20221D)](https://github.com/rezzt-dev/ourmeal-app/releases/tag/v1.0.0) ![android 14 o superior](https://img.shields.io/badge/android-14_o_superior-FA9154?style=flat-square&logo=android&logoColor=white&labelColor=20221D) ![kotlin 1.9.0](https://img.shields.io/badge/kotlin-1.9.0-FA9154?style=flat-square&logo=kotlin&logoColor=white&labelColor=20221D) ![funciona sin conexión](https://img.shields.io/badge/conexión-no_necesaria-9AAD8C?style=flat-square&labelColor=20221D) [![licencia no comercial](https://img.shields.io/badge/licencia-no_comercial-9AAD8C?style=flat-square&labelColor=20221D)](license.md)

[qué hace](#que-puedes-hacer) · [cómo funciona](#como-funciona) · [privacidad](#tus-datos-son-tuyos) · [instalación](#instalacion) · [preguntas](#preguntas-frecuentes) · [información técnica](#informacion-tecnica)

</div>

---

## QUE ES OURMEAL

ourmeal es una aplicación android para decidir qué se come en casa y comprar lo que hace falta. apuntas las comidas y las cenas de la semana, conviertes esos platos en una lista de la compra y la vas marcando en la tienda.

está pensada para familias, parejas y cualquier persona que quiera dejar de improvisar cada día o de perder la lista en un trozo de papel. la interfaz está en español.

## QUE PUEDES HACER

<table>
  <tr>
    <td width="50%" valign="top">
      <img src=".docs/assets/readme/icono-menu.svg" width="44" alt=""><br><br>
      <strong>planificar la semana</strong><br>
      escribe la comida y la cena de cada día. ourmeal te sugiere platos de otras semanas y te avisa si repites. los cambios se guardan solos.
    </td>
    <td width="50%" valign="top">
      <img src=".docs/assets/readme/icono-compra.svg" width="44" alt=""><br><br>
      <strong>pasar del menú a la compra</strong><br>
      añade los ingredientes de tus platos a una lista, sin productos duplicados. la próxima vez, la aplicación los recordará.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <img src=".docs/assets/readme/icono-recorrido.svg" width="44" alt=""><br><br>
      <strong>comprar en tu orden</strong><br>
      marca los productos según los coges. ourmeal aprende tu recorrido por la tienda y ordena así las siguientes listas.
    </td>
    <td width="50%" valign="top">
      <img src=".docs/assets/readme/icono-precios.svg" width="44" alt=""><br><br>
      <strong>calcular el gasto</strong><br>
      anota precios y cantidades si te interesa. verás el total estimado y la aplicación recordará el último precio.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <img src=".docs/assets/readme/icono-historial.svg" width="44" alt=""><br><br>
      <strong>repetir una compra</strong><br>
      consulta tus compras anteriores en <code>Mis compras</code> y convierte cualquiera de ellas en una lista nueva con un toque.
    </td>
    <td width="50%" valign="top">
      <img src=".docs/assets/readme/icono-compartir.svg" width="44" alt=""><br><br>
      <strong>compartir con los tuyos</strong><br>
      envía el menú o la lista como texto o como imagen. quien los recibe no necesita tener ourmeal.
    </td>
  </tr>
</table>

además, el widget `Menú de hoy` muestra la comida y la cena del día en la pantalla de inicio.

## COMO FUNCIONA

1. **planifica.** elige un día y escribe qué vas a comer y a cenar.
2. **prepara.** toca `Preparar la compra`, revisa los ingredientes de cada plato y elige una lista.
3. **compra.** abre la lista en la tienda y marca cada producto cuando lo metas en la cesta.
4. **repite.** la semana siguiente tendrás a mano tus platos, ingredientes y compras anteriores.

la [guía de uso](.docs/info-project/informacion-ayuda.md) explica cada función paso a paso.

## TUS DATOS SON TUYOS

- **sin cuenta:** no hay registro ni inicio de sesión.
- **sin conexión:** la aplicación funciona sin internet.
- **sin permisos:** no pide acceso a tus contactos, fotos ni ubicación.
- **en tu teléfono:** tus menús y listas se guardan en el dispositivo, y solo se comparten cuando tú lo eliges.

> [!NOTE]
> si tienes activada la copia de seguridad de android, el sistema puede incluir en ella los datos de ourmeal.

## INSTALACION

necesitas un teléfono con **android 14 o superior**.

1. descarga [`ourmeal-release-1.0.apk`](https://github.com/rezzt-dev/ourmeal-app/releases/download/v1.0.0/ourmeal-release-1.0.apk) desde el teléfono. ocupa 12,2 mb.
2. ábrelo y, si android lo pide, permite instalar aplicaciones desde tu navegador o gestor de archivos.
3. confirma la instalación. si tienes una beta, instala la 1.0 encima, sin desinstalarla, para conservar tus datos.

las novedades y la suma sha-256 del archivo están en la [release `v1.0.0`](https://github.com/rezzt-dev/ourmeal-app/releases/tag/v1.0.0). si prefieres generar tu propio apk, puedes [compilar el proyecto](#compilar-el-proyecto).

## PREGUNTAS FRECUENTES

<details>
<summary><strong>¿puedo usarla en un iphone?</strong></summary>
<br>

no. ourmeal es una aplicación solo para android.

</details>

<details>
<summary><strong>¿se sincroniza con el teléfono de otra persona?</strong></summary>
<br>

no. cada teléfono guarda sus propios datos, pero puedes enviar el menú o una lista como texto o como imagen.

</details>

<details>
<summary><strong>¿ourmeal sabe qué ingredientes lleva cada plato?</strong></summary>
<br>

no los adivina: los escribes tú la primera vez y la aplicación los recuerda para las siguientes.

</details>

<details>
<summary><strong>¿de dónde salen los precios?</strong></summary>
<br>

de lo que tú anotas. la aplicación no consulta precios de supermercados, así que el total es una estimación.

</details>

<details>
<summary><strong>¿qué pasa si borro algo sin querer?</strong></summary>
<br>

justo después de borrar una lista, un producto o una compra puedes tocar `Deshacer`.

</details>

---

## INFORMACION TECNICA

ourmeal es una aplicación android nativa con un solo módulo, sin servidor ni base de datos externa.

| área | tecnología |
|---|---|
| lenguaje | kotlin 1.9.0 con corrutinas |
| interfaz | vistas xml, view binding y material 3 |
| datos | ficheros json locales con gson y escritura atómica |
| versiones de android | mínima 14 (api 34), objetivo 15 (api 35) |
| construcción | gradle 8.7 y android gradle plugin 8.6.0 |
| pruebas | junit 4 y espresso |

### COMPILAR EL PROYECTO

necesitas git, jdk 17 o superior y el sdk de android 15 (api 35). lo más cómodo es usar android studio:

1. clona el repositorio.

   ```bash
   git clone https://github.com/rezzt-dev/ourmeal-app.git
   ```

2. abre la carpeta `ourmeal-app/android-app` en android studio y espera a que termine la sincronización.
3. conecta un teléfono o inicia un emulador y pulsa `Run`.

también puedes generar el apk desde el terminal, con el sdk de android ya configurado:

```bash
cd ourmeal-app/android-app
./gradlew assembleDebug
```

el resultado queda en `app/build/outputs/apk/debug/app-debug.apk`, dentro de `android-app/`.

### ARQUITECTURA

```mermaid
flowchart LR
    A["pantallas y widget"] --> B["controller/<br>persistencia y adaptadores"]
    A --> C["model/<br>lógica en kotlin puro"]
    B --> C
    B --> D[("json local")]
```

```text
ourmeal-app/
├── android-app/     código de la aplicación
├── .docs/           guías y documentación
├── changelog.md     historial de cambios
└── license.md       licencia
```

### COMPROBACIONES

desde `android-app/`:

```bash
./gradlew testDebugUnitTest          # pruebas unitarias
./gradlew lintDebug                  # análisis estático
./gradlew connectedDebugAndroidTest  # pruebas en un teléfono o emulador
```

### MAS DOCUMENTACION

- [información técnica completa](.docs/info-project/informacion-tecnica.md)
- [guía de desarrollo y convenciones](agents.md)
- [historial de cambios](changelog.md)

## CONTRIBUIR

¿has encontrado un error o tienes una idea? abre una [issue](https://github.com/rezzt-dev/ourmeal-app/issues). para proponer código, haz un fork, crea una rama y envía una pull request a `main` con las comprobaciones pasadas.

## LICENCIA

puedes usar, modificar y compartir ourmeal con fines personales, educativos, de investigación académica o de evaluación no comercial, conservando el aviso de licencia. el uso comercial requiere autorización previa y por escrito del autor. consulta la [licencia completa](license.md).

<div align="center">
<br>

hecho por [rezzt-dev](https://github.com/rezzt-dev)

</div>
