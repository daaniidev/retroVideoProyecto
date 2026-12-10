# Uso de IA en la distribución

## 1. Icono de la aplicación

**Qué necesitábamos:** queríamos un icono personalizado para la aplicación y el instalador. Aunque el proyecto no recoge esta posibilidad, usamos IA para la generación de la imagen.

**Herramienta:** ChatGPT (generación de imágenes).

**Qué se preguntó:** primero le pedimos a la IA que nos escribiera el prompt, con este mensaje:

```
Genérame un prompt para crear la imagen para una app llamada RetroVideo
```

Con el prompt que nos devolvió generamos la imagen:

```
App icon for a retro video rental store desktop application called "RetroVid".
A single VHS videotape cassette seen from the front, slightly tilted, as the
only main element. Flat vector style with bold, clean shapes and a thick
outline, no tiny details. Palette: bright mustard yellow and deep forest
green, with white details, on a dark green rounded-square background.
Centered composition with comfortable padding. No text, no letters, no
watermark. Must stay clearly recognizable when scaled down to 16x16 and
32x32 pixels. Square 1024x1024.
```

**Qué se usó:** la imagen generada, guardada como `recursos/icono.png`.

## 2. Conversión del icono a .ico

**Qué necesitábamos:** jpackage necesita el icono en formato `.ico` para el instalador de Windows, y la imagen generada tenía las esquinas negras en vez de transparentes.

**Qué se preguntó:** como convertirlo a `.ico`.

**Qué se usó:** la web: https://convertio.co/es/png-ico/

## 3. Jar ejecutable con las librerías incluidas

**Qué necesitábamos:** un único jar que se pudiera ejecutar solo y pasárselo a jpackage para crear el instalador.

**Herramienta:** Claude Code.

**Cómo la usamos:** le dimos acceso al proyecto para que revisara el código y la configuración de NetBeans y nos dijera por qué el jar no servía para distribuirlo.

**Qué encontró (el output):** el jar que genera NetBeans por defecto no lleva dentro FlatLaf ni el driver de SQLite. Los deja aparte en `dist/lib` y los enlaza con el `Class-Path` del manifiesto, así que si el jar se ejecuta sin esa carpeta al lado la aplicación no arranca: falla con `NoClassDefFoundError: com/formdev/flatlaf/FlatLightLaf` o con `No suitable driver found for jdbc:sqlite`. Además vio que el `try/catch (Exception)` de `Main` no atrapa ese error, porque `NoClassDefFoundError` no es una `Exception`, y la ventana ni siquiera llega a abrirse.

También revisó los jar de `lib` y vio que FlatLaf y sqlite-jdbc son multi-release (sqlite-jdbc trae clases en `META-INF/versions/9`), y que sqlite-jdbc registra el driver en `META-INF/services/java.sql.Driver`, que es lo que permite a `DriverManager` encontrarlo sin cargarlo a mano. Las dos cosas había que conservarlas al juntar los jar.

**Qué propuso y usamos:** añadir un target `-post-jar` en `build.xml`, que se ejecuta después del build normal y crea `dist/retroVideosProyecto-1.0.jar` uniendo nuestras clases con el contenido de los jar de `dist/lib`. Revisamos lo que hacía cada parte antes de dejarlo:

- `excludes="META-INF/*"` en nuestro jar, para que no se mezcle el manifiesto original con el nuevo.
- `duplicate="preserve"`, para que si un archivo está repetido se quede el primero en vez de dar error.
- `Multi-Release: true` en el manifiesto, porque sin ese atributo Java ignora las clases de `META-INF/versions`.
