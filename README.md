# Kata 2 - Entrada, salida y carga de datos

## Objetivo

En esta práctica he trabajado la entrada y salida de datos en Java mediante streams. El programa lee un conjunto de videojuegos destacados entre 2016 y 2025 desde un InputStream, convierte cada fila en un objeto Game, cuenta cuántos juegos hay de cada género y escribe ese resumen en un OutputStream.

La idea principal es separar tres cosas: de dónde vienen los datos, qué se hace con ellos y a dónde va el resultado. Así la misma lógica funciona igual leyendo de un fichero o de una URL, y puede escribir en la consola o en un fichero sin cambiar nada.

## Dependencias y versión de JDK

- JDK 27
- Maven, que gestiona la compilación a través del pom.xml
- IntelliJ IDEA Community
- No se usan librerías externas

## Cómo compilar y ejecutar

1. Abrir la carpeta del proyecto en IntelliJ IDEA.
2. Esperar a que IntelliJ cargue el proyecto Maven.
3. Abrir src/main/java/software/ulpgc/Main.java.
4. Ejecutar con Shift + F10 o con el botón verde que aparece junto al método main.

Las rutas de los ficheros son relativas a la carpeta del proyecto, así que funciona en cualquier ordenador sin cambiar nada. La prueba con URL necesita conexión a internet.

## Estructura

```
kata2/
├── pom.xml
├── README.md
├── .gitignore
└── src/main/
    ├── java/software/ulpgc/
    │   ├── model/
    │   │   └── Game.java
    │   ├── io/
    │   │   ├── GameLoader.java
    │   │   ├── FileGameLoader.java
    │   │   ├── UrlGameLoader.java
    │   │   └── SummaryWriter.java
    │   ├── GameStatistics.java
    │   └── Main.java
    └── resources/
        ├── games.tsv
        ├── games.csv
        ├── games_reordered.tsv
        ├── empty.tsv
        └── malformed.tsv
```

El código está en el paquete software.ulpgc, dividido en dos subpaquetes: model para los datos e io para todo lo que lee o escribe. GameStatistics y Main están en el paquete principal porque no leen ni escriben nada: uno calcula y el otro conecta las piezas.

### Clases

- Game: record que representa una fila del dataset, con el título, el año, el género y el estudio.
- GameLoader: interfaz de carga. Su método loadAllGames() devuelve la lista de todos los juegos.
- FileGameLoader: implementa GameLoader leyendo un fichero TSV (columnas separadas por tabuladores).
- UrlGameLoader: implementa GameLoader descargando un fichero CSV (columnas separadas por punto y coma) desde una URL.
- GameStatistics: recibe la lista de juegos y cuenta cuántos hay de cada género con countByGenre().
- SummaryWriter: recibe el resumen y un OutputStream y escribe una línea por género, ordenadas alfabéticamente.
- Main: elige el origen y el destino de los datos y conecta las piezas.

### Decisiones de diseño

- Los dos loaders leen el contenido completo como bytes y lo convierten a texto con UTF-8, para que las tildes se lean bien. Después lo parten en líneas, se saltan la cabecera y convierten cada línea en un Game.
- El separador y la cabecera son responsabilidad de cada loader. Por eso uno lee TSV y el otro CSV con punto y coma, y el resto del programa no nota la diferencia.
- Las variables se declaran con el tipo general (InputStream, OutputStream, GameLoader) y no con la clase concreta, para que el código no dependa del origen ni del destino.
- GameStatistics no abre ficheros ni URLs: solo recibe una lista de juegos.
- SummaryWriter no sabe si escribe en la consola o en un fichero. Recibe el OutputStream desde fuera y no lo cierra, porque no es quien lo ha abierto. Solo hace flush para que el texto llegue al destino. El fichero de salida lo abre y lo cierra Main con try-with-resources.
- El resumen se escribe ordenado por género, para que el resultado sea siempre el mismo aunque se reordenen las filas del fichero.
- Los errores no devuelven null. Si no se puede leer el fichero o la URL, se lanza una excepción con el nombre del fichero o la dirección. Si una fila está mal formada (le faltan columnas o el año no es un número), se lanza una excepción con el contenido de esa fila y no se carga el fichero.
- Para añadir otro origen basta con crear otra clase que implemente GameLoader. Para cambiar el destino basta con pasar otro OutputStream al SummaryWriter.

## Verificación

| Prueba | Resultado |
| --- | --- |
| Fichero TSV correcto | Resumen por consola. Los géneros suman 52 juegos |
| URL con el CSV | El mismo resumen que con el fichero |
| Salida por consola | Se muestra el resumen |
| Salida a fichero | El mismo resumen en summary.txt |
| Fichero con las filas reordenadas | El mismo resumen que con el original |
| Ruta inexistente | Error: Cannot read games file: src/main/resources/noexiste.tsv |
| URL inexistente | Error: Cannot read games file: (dirección) |
| Fichero vacío | Resumen vacío, sin error |
| Fila mal formada | Error: Invalid line: (contenido de la fila) |

Salida con el fichero correcto:

```
Acción: 11
Aventura: 9
Cartas: 2
Plataformas: 10
RPG: 8
Roguelike: 3
Shooter: 4
Simulación: 2
Terror: 3
```

## Flujo Git y GitHub

Se sigue el mismo flujo que en la kata 1:

- main: versión final que funciona.
- develop: rama donde se trabaja. Solo se pasa a main cuando todo funciona.
- repetition-1, repetition-2, repetition-3: una rama por repetición, creada al terminarla, con el estado del código en ese momento.

El .gitignore excluye la carpeta .idea y todo lo que genera la compilación (target, .class y .jar). Los ficheros de datos sí se suben, porque son pequeños y hacen falta para ejecutar las pruebas. El fichero summary.txt que genera el programa no se sube.

## Repeticiones de la kata

Cada repetición mantiene la misma estructura: cargador, entidad, transformación y escritor.

- Repetición 1 (06/12/2026): lectura desde un fichero TSV y desde una URL con un CSV, y escritura en consola y en fichero. Me costó entender la diferencia entre InputStream, Reader y Writer, y por qué el writer no debe cerrar el stream que recibe.
