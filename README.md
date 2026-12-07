# Kata 2 - Entrada, salida y carga de datos

## Objetivo

En esta práctica he trabajado la entrada y salida de datos en Java mediante streams. El programa lee un conjunto de videojuegos destacados entre 2016 y 2025 desde un InputStream, convierte cada fila en un objeto Game, cuenta cuántos juegos hay de cada género y escribe ese resumen en un OutputStream.

La idea principal es separar tres cosas: de dónde vienen los datos, qué se hace con ellos y a dónde va el resultado. Así la misma lógica funciona igual leyendo de un recurso, de un fichero o de una URL, y puede escribir en la consola, en un fichero o en memoria sin cambiar nada.

## Dependencias y versión de JDK

- JDK 27 (Reader.readAllLines() necesita Java 25 o superior)
- Maven, que gestiona la compilación a través del pom.xml
- IntelliJ IDEA Community
- No se usan librerías externas

## Cómo compilar y ejecutar

1. Abrir la carpeta del proyecto en IntelliJ IDEA.
2. Esperar a que IntelliJ cargue el proyecto Maven.
3. Abrir src/main/java/software/ulpgc/Main.java.
4. Ejecutar con Shift + F10 o con el botón verde que aparece junto al método main.

Los datos se leen como recursos del proyecto o con rutas relativas a la carpeta del proyecto, así que funciona en cualquier ordenador sin cambiar nada.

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
    │   │   ├── ResourceGameLoader.java
    │   │   ├── FileGameLoader.java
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
- ResourceGameLoader: implementa GameLoader leyendo un recurso del proyecto, que se busca por su nombre (por ejemplo /games.tsv) y no por una ruta del disco.
- FileGameLoader: implementa GameLoader leyendo un fichero del disco.
- GameStatistics: recibe la lista de juegos y cuenta cuántos hay de cada género con countByGenre().
- SummaryWriter: recibe el resumen y un OutputStream y escribe una línea por género, ordenadas alfabéticamente.
- Main: elige el origen y el destino de los datos y conecta las piezas.

### Decisiones de diseño

- Los loaders reciben en el constructor el origen y el separador de columnas. Así el mismo loader sirve para leer el TSV (separado por tabuladores) y el CSV (separado por punto y coma), y el resto del programa no nota la diferencia.
- Los loaders convierten el InputStream en un Reader con InputStreamReader y UTF-8, para que las tildes se lean bien, y leen todas las líneas con readAllLines(). Después se saltan la cabecera y convierten cada línea en un Game.
- Lo único que cambia entre los loaders es cómo se consigue el InputStream: FileInputStream para un fichero y getResourceAsStream para un recurso.
- Las variables se declaran con el tipo general (InputStream, OutputStream, GameLoader) y no con la clase concreta, para que el código no dependa del origen ni del destino.
- GameStatistics no abre ficheros ni recursos: solo recibe una lista de juegos.
- SummaryWriter no sabe si escribe en la consola, en un fichero o en memoria. Recibe el OutputStream desde fuera y no lo cierra, porque no es quien lo ha abierto. Solo hace flush para que el texto llegue al destino.
- El resumen se escribe ordenado por género, para que el resultado sea siempre el mismo aunque se reordenen las filas del fichero.
- Los errores no devuelven null:
    - Si un recurso no existe, getResourceAsStream devuelve null, así que se comprueba antes de leer y se lanza una IllegalArgumentException con el nombre del recurso.
    - Si falla la lectura de un fichero o un recurso, se lanza una UncheckedIOException con su nombre.
    - Si una fila está mal formada (le faltan columnas o el año no es un número), se lanza una IllegalArgumentException con el contenido de esa fila.
- Para añadir otro origen basta con crear otra clase que implemente GameLoader. Para cambiar el destino basta con pasar otro OutputStream al SummaryWriter.

## Verificación

| Prueba | Resultado |
| --- | --- |
| Recurso TSV -> consola | Resumen por consola. Los géneros suman 52 juegos |
| Recurso CSV -> consola | El mismo resumen |
| Fichero TSV -> consola | El mismo resumen |
| Recurso TSV -> memoria | El mismo resumen, recuperado de memoria como texto (106 bytes) |
| Recurso con las filas reordenadas | El mismo resumen |
| Recurso inexistente | Error: Resource not found: /noexiste.tsv |
| Fichero inexistente | Error: Cannot read games file: (ruta del fichero) |
| Recurso vacío | Resumen vacío, sin error |
| Fila mal formada | Error: Invalid line: (contenido de la fila) |

Salida con los datos correctos:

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

- master: versión final que funciona.
- develop: rama donde se trabaja. Solo se pasa a master cuando todo funciona.
- repetition-1, repetition-2, repetition-3: una rama por repetición, creada al terminarla, con el estado del código en ese momento.

Los commits de cada repetición empiezan por su número (por ejemplo, "Repetition 2: ...").

El .gitignore excluye la carpeta .idea, todo lo que genera la compilación (target, .class y .jar) y el fichero summary.txt que genera el programa. Los ficheros de datos sí se suben, porque son pequeños y hacen falta para ejecutar las pruebas.

## Repeticiones de la kata

Cada repetición mantiene la misma estructura: cargador, entidad, transformación y escritor.

- Repetición 1 (05/12/2026): lectura desde un fichero TSV y desde una URL con un CSV, y escritura en consola y en fichero. Me costó entender la diferencia entre InputStream, Reader y Writer, y por qué el writer no debe cerrar el stream que recibe.
- Repetición 2 (07/12/2026): como variación, se lee desde un recurso del proyecto y se escribe el resumen en memoria con ByteArrayOutputStream. También cambié la forma de leer: en lugar de leer todos los bytes y convertirlos a texto, uso un Reader con readAllLines(). Además, los loaders reciben ahora el separador, así que cualquiera de ellos puede leer tanto el TSV como el CSV.