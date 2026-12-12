# RetroVid

Aplicación de escritorio para gestionar un videoclub: catálogo de películas, socios, alquileres y valoraciones. Realizado con Java y Swing. La app guarda los datos en una base de datos local (SQLite).

## 1. Temática y autores

**Temática:** RetroVid, gestión de un videoclub.

- **Daniel** daaniidev -> https://github.com/daaniidev: modelo, capa de datos y distribución.
- **Marcos** MVM030 -> https://github.com/MVM030: interfaz gráfica.

### Funcionalidades

- **Películas:** alta, edición y borrado, con título, director, año, formato, género, número de copias y carátula. Buscador y media de valoraciones de cada película.
- **Socios:** alta y edición de socios con datos de nombre, email, teléfono, fecha de alta, VIP y foto, con un buscador.
- **Alquileres:** registro de alquileres con fecha prevista de devolución, devolución de películas y aviso de los alquileres atrasados.
- **Devolución con recargo:** al devolver una película se muestra un ticket con los días de retraso y el recargo, que se puede guardar en `.txt`. Cada día de retraso cuesta 0,50 € (los socios VIP pagan la mitad).
- **Valoraciones:** cada socio puede puntuar una película de 1 a 5 y dejar un comentario. Solo se puede hacer una valoración por socio y película.
- **Catálogos:** gestión de formatos (VHS, Beta, LaserDisc, DVD) y géneros.
- **Estado:** número de películas, alquileres activos y alquileres atrasados.

### Especificaciones

- Java 21
- Swing, con FlatLaf -> https://www.formdev.com/flatlaf/ | (v3.7.2)
- SQLite con sqlite-jdbc -> https://github.com/xerial/sqlite-jdbc | (v3.54.1.0)
- NetBeans (proyecto Ant)

Las dos librerías están en la carpeta `lib`.

```
src/es/izquierdofp/retrovid/
├── Main.java          Entrada: prepara la base de datos y abre la ventana
├── modelo/            Clases del dominio: Pelicula, Socio, Alquiler, Valoracion, Formato, Genero
├── datos/             DAOs: DatabaseManager y un DAO por tabla, más EstadisticasDAO
└── vista/             Ventana principal, paneles, diálogos y modelos de tabla
recursos/              Icono de la aplicación (.png y .ico)
lib/                   Librerías externas
```

## 2. Requisitos del sistema

| | Instalador | JAR |
|---|---|---|
| Sistema operativo | Windows 10 u 11 de 64 bits | Windows, macOS o Linux |
| Java | No hace falta; el instalador lleva su propio JRE | Java 21 o superior |
| Espacio en disco | Unos 230 MB | Unos 15 MB |

## 3. Instalación paso a paso

### Con el instalador (Windows)

1. Descargar `RetroVid-1.0.0.exe` de la Release v1.0 -> https://github.com/daaniidev/retroVideoProyecto/releases/tag/v1.0

   ![Instalador en la carpeta Descargas](capturas/02-carpeta-descargas.png)

2. Al abrirlo, puede que Windows SmartScreen avise de que es una aplicación desconocida, porque el instalador no está firmado. Pulsar **Más información** y después **Ejecutar de todas formas**.
3. Seguir el asistente: elegir la carpeta de instalación y pulsar **Instalar**.

   ![Bienvenida del asistente](capturas/03-asistente-bienvenida.png)
   ![Carpeta de destino](capturas/04-asistente-carpeta-destino.png)
   ![Listo para instalar](capturas/05-asistente-listo-para-instalar.png)
   ![Instalación completada](capturas/06-asistente-completado.png)

4. Cuando termina, RetroVid aparece en el escritorio y en el menú Inicio.

   ![Acceso directo en el escritorio](capturas/07-acceso-escritorio.png)
   ![RetroVid en el menú Inicio](capturas/16-menu-inicio.png)

5. Al abrirla se crea la base de datos con los datos de prueba.
6. La aplicación aparece en **Configuración → Aplicaciones**, desde donde se puede desinstalar.

   ![RetroVid en Aplicaciones instaladas](capturas/17-aplicaciones-instaladas.png)

### Con el JAR

1. Instalar Java 21 o superior.
2. Descargar `retroVideosProyecto-1.0.jar` de la Release v1.0 -> https://github.com/daaniidev/retroVideoProyecto/releases/tag/v1.0 y guardarlo en cualquier carpeta.
3. Abrirlo con doble clic o desde una terminal:

   ```
   java -jar retroVideosProyecto-1.0.jar
   ```

   ![El JAR en macOS (izquierda) y la app instalada en Windows (derecha)](capturas/18-jar-mac-y-windows.png)

### Desde el código

Abrir el proyecto en NetBeans, hacer *Clean and Build* y ejecutarlo. La clase principal es `es.izquierdofp.retrovid.Main`.

## 4. Uso rápido

La ventana principal tiene tres pestañas:

- **Películas:** lista del catálogo con buscador. Desde aquí se añaden, editan y borran películas. Al seleccionar una se ven sus valoraciones y su media, y se pueden añadir valoraciones nuevas.
- **Socios:** lista de socios con buscador para darlos de alta o editarlos.
- **Alquileres:** lista de alquileres. Desde aquí se registra un alquiler nuevo y se devuelve una película. Al devolverla aparece el ticket con los días de retraso y el recargo, y se puede guardar en `.txt`.

Los formatos y géneros se gestionan desde el menú. La barra inferior muestra cuántas películas hay, cuántos alquileres están activos y cuántos van con retraso.

![Pestaña Películas](capturas/08-app-peliculas.png)
![Pestaña Socios](capturas/09-app-socios.png)
![Pestaña Alquileres](capturas/10-app-alquileres.png)

Devolución de un alquiler:

![Alquiler seleccionado](capturas/11-devolucion-seleccion.png)
![Confirmar la devolución](capturas/12-devolucion-confirmar.png)
![Ticket de devolución](capturas/13-devolucion-ticket.png)
![Guardar el ticket](capturas/14-devolucion-guardar-ticket.png)
![Ticket guardado](capturas/15-devolucion-ticket-guardado.png)

## 5. Configuración y administración

### Dónde está la base de datos

La base de datos se crea sola la primera vez que se abre la aplicación, en:

```
C:\Users\<tu usuario>\.retrovid\retrovid.db
```

En Linux y macOS (si se usa el JAR) es `~/.retrovid/retrovid.db`. Se guarda en la carpeta del usuario, no en la del programa.

Tiene seis tablas: `formato`, `genero`, `socio`, `pelicula`, `alquiler` y `valoracion`, con claves foráneas activadas.

### Datos de prueba

Si la base de datos está vacía, se cargan datos de ejemplo:

- 4 formatos y 6 géneros
- 8 socios, 2 de ellos VIP
- 11 películas
- 15 alquileres: 11 devueltos y 4 sin devolver (2 atrasados, 1 en plazo y 1 que vence ese día). Las fechas se calculan a partir del día en que se abre la app.
- 10 valoraciones

### Tema claro u oscuro

Desde el menú **Ver** se elige **Tema Claro** o **Tema Oscuro**. El cambio se aplica al momento, sin cerrar la aplicación. No se guarda: cada vez que se abre, empieza en el tema claro.

![Menú Ver con los dos temas](capturas/19-menu-ver-tema.png)
![Películas en tema oscuro](capturas/20-oscuro-peliculas.png)
![Socios en tema oscuro](capturas/21-oscuro-socios.png)
![Alquileres en tema oscuro](capturas/22-oscuro-alquileres.png)

### Copia de seguridad y restauración

- **Copia de seguridad:** con la aplicación cerrada, copiar el archivo `retrovid.db` a otro sitio.
- **Restauración:** con la aplicación cerrada, volver a poner la copia en `C:\Users\<tu usuario>\.retrovid\` con el nombre `retrovid.db`, sustituyendo el que haya.

### Empezar de cero

Cerrar la aplicación y borrar `retrovid.db`. Al abrirla otra vez se crea una base de datos nueva con los datos de prueba.

### Actualizar a una versión nueva

- **Con el instalador:** desinstalar la versión anterior desde **Configuración → Aplicaciones** e instalar la nueva.
- **Con el JAR:** sustituir el `.jar` antiguo por el nuevo.

En los dos casos los datos se mantienen, porque la base de datos no está en la carpeta del programa. Por si acaso, conviene hacer antes una copia de seguridad.

### Desinstalar

Desde **Configuración → Aplicaciones → RetroVid → Desinstalar**. El desinstalador borra la carpeta del programa, pero **no la base de datos**. Para eliminarla también, borrar la carpeta `C:\Users\<tu usuario>\.retrovid` a mano.

## 6. Métodos de empaquetado

| Método | Qué es | Ventajas | Inconvenientes |
|---|---|---|---|
| JAR normal | El jar de NetBeans, con las librerías en `lib/`. Para desarrollar | Pesa poco | Necesita Java y la carpeta `lib/` al lado |
| JAR con dependencias | Un solo jar con las librerías dentro (`-post-jar`). Para quien ya tiene Java | Un único archivo, vale para cualquier sistema | Necesita Java 21; no se instala |
| Imagen de aplicación | Carpeta de `jpackage` con un `.exe`, el jar y su propio Java. Versión portable | No necesita Java | Ocupa más; no se instala |
| Instalador nativo | `.exe` o `.msi` hecho con `jpackage`. Para el usuario final | Se instala y desinstala como cualquier programa; no necesita Java | Solo Windows; aviso de SmartScreen |

## 7. Estructura del paquete de instalación

```
C:\Program Files\RetroVid\
├── RetroVid.exe
├── app\
│   ├── .package
│   ├── RetroVid.cfg
│   └── retroVideosProyecto-1.0.jar
└── runtime\
    ├── bin\
    │   └── server\
    ├── conf\
    │   ├── management\
    │   └── security\
    ├── legal\
    ├── lib\
    │   ├── jfr\
    │   └── security\
    └── release
```

## Uso de IA

Lo que se hizo con ayuda de IA está documentado en IA.md
