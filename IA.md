# Uso de IA en la distribución

## 1. Icono de la aplicación

**Herramienta:** ChatGPT (generación de imágenes).

**Qué necesitábamos:** un icono propio para la aplicación y el instalador.

**Qué preguntamos:** primero le pedimos que nos escribiera el prompt:

```
Genérame un prompt para crear la imagen para una app llamada RetroVideo
```

Y con el prompt que nos dio generamos la imagen:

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

**Qué usamos:** la imagen que salió, guardada como `recursos/icono.png`.

## 2. Conversión del icono a .ico

**Qué necesitábamos:** jpackage pide el icono en `.ico` para Windows, y la imagen que nos dio la IA tenía las esquinas negras en vez de transparentes.

**Qué usamos:** aquí no usamos IA. Ya conocíamos la web https://convertio.co/es/png-ico/ y la usamos para convertirlo. El resultado es `recursos/icono.ico`.

## 3. JAR con las librerías dentro (-post-jar)

**Herramienta:** Claude Code.

**Qué necesitábamos:** el jar que hace NetBeans solo funciona si tiene la carpeta `lib` al lado, y nos piden un jar que vaya solo.

**Qué preguntamos:** le dejamos ver el proyecto y le preguntamos por qué el jar no arrancaba si lo copiábamos solo, y cómo meter FlatLaf y sqlite-jdbc dentro.

**Qué nos dijo:** que NetBeans deja las librerías aparte en `dist/lib` y las enlaza, así que sin esa carpeta falla con `NoClassDefFoundError: com/formdev/flatlaf/FlatLightLaf` o con `No suitable driver found for jdbc:sqlite`. También vio que sqlite-jdbc se registra en `META-INF/services/java.sql.Driver` y que las dos librerías traen clases en `META-INF/versions`, y que eso había que mantenerlo al juntarlo todo.

**Qué usamos:** el target `-post-jar` de los apuntes, que está al final del `build.xml`. Lo único que cambiamos por lo que nos dijo la IA fue añadir `Multi-Release: true` al manifiesto.

**Explicación:** `-post-jar` se ejecuta solo después del Build. Crea `dist/retroVideosProyecto-1.0.jar` juntando nuestras clases con lo que hay dentro de los jar de `lib`:

- A nuestro jar le quitamos el `META-INF` (`excludes="META-INF/*"`) para que no se mezcle su manifiesto con el nuevo.
- `duplicate="preserve"` hace que, si un archivo está repetido, se quede el primero en vez de dar error.
- En el manifiesto ponemos `Main-Class`, para que se abra con doble clic, y `Multi-Release: true`, porque sin eso Java no usa las clases de `META-INF/versions`.

Lo probamos copiando el jar solo a otra carpeta, sin `lib`, y se abre bien y carga los datos.

## 4. Instalador de Windows con jpackage y WiX

**Herramienta:** Claude Code.

**Qué necesitábamos:** un instalador para Windows que lleve Java dentro, para que funcione en un ordenador que no lo tenga.

**Dónde lo hicimos:** jpackage solo crea instaladores del sistema en el que se ejecuta, y nosotros trabajamos en un Mac. Así que montamos una máquina virtual de Windows 11 con UTM e instalamos ahí el JDK 21 de Windows x64, para que el instalador sirva en cualquier Windows de 64 bits. Claude Code nos ayudó a montar la máquina virtual.

**Qué falló:** primero lo intentamos solo con el JDK y jpackage dio este error:

```
Can not find WiX tools (light.exe, candle.exe)
Download WiX 3.0 or later from https://wixtoolset.org and add it to the PATH.
Error: Invalid or unsupported type: [exe]
```

jpackage no hace el `.exe` por sí mismo: usa WiX para crearlo. Descargamos WiX 3.14 de su GitHub, lo añadimos al `PATH` y ya funcionó.

**Qué preguntamos:** cómo hacer el instalador con jpackage y qué opciones poner para que tenga nombre, versión, autor, icono y acceso en el menú Inicio.

**Qué usamos:** este comando, desde la carpeta donde estaba el jar:

```
jpackage --type exe --name RetroVid --app-version 1.0.0 --vendor "Daniel y Marcos" --description "Gestion de un videoclub" --icon recursos\icono.ico --input input --main-jar retroVideosProyecto-1.0.jar --main-class es.izquierdofp.retrovid.Main --win-menu --win-menu-group RetroVid --win-shortcut --win-dir-chooser --dest salida
```

**Explicación:**

- `--type exe` crea el instalador. Con `--type app-image` sale solo la carpeta con el programa, sin instalar; la usamos para ver qué hay dentro (el árbol del README).
- `--name`, `--app-version`, `--vendor`, `--description` e `--icon` ponen el nombre, la versión 1.0.0, nuestros nombres, la descripción y el icono.
- `--input` es la carpeta con el jar, y `--main-jar` y `--main-class` dicen qué jar y qué clase arrancar.
- `--win-menu` y `--win-menu-group` crean el acceso en el menú Inicio, `--win-shortcut` el del escritorio y `--win-dir-chooser` deja elegir la carpeta al instalar.
- jpackage mete en la carpeta `runtime` un Java recortado, por eso no hace falta tener Java instalado.

Sale `RetroVid-1.0.0.exe`, que es el que está en la Release.
