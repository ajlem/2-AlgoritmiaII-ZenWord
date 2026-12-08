# ZenWord: Juego de palabras en Android

Repositorio con el proyecto de la asignatura **Algoritmia II** (Grado en Ingeniería Informática, 2º curso).

El proyecto consiste en una aplicación Android desarrollada en Java que implementa un juego de formación de palabras (estilo *word puzzle*), poniendo especial énfasis en el uso de **estructuras de datos basadas en hashing** y algoritmos eficientes de búsqueda y selección.

![Captura del juego](zenword.png)

## Contenido

| Archivo / Carpeta | Descripción |
|---|---|
| `ZenWord2/` | Proyecto Android completo (Android Studio) |
| `ZenWord2/app/src/main/java/com/zen/zenword/MainActivity.java` | Lógica principal del juego (toda la implementación) |
| `ZenWord2/app/src/main/res/` | Recursos: layouts, imágenes, diccionarios, etc. |
| `ZenWord2/app/src/main/res/raw/paraules2.dic` | Diccionario de palabras en catalán (con y sin acentos) |
| `ZenWord2/app/src/main/res/raw/catdic.txt` | Diccionario auxiliar |

## Descripción del juego

El jugador dispone de un conjunto de letras (extraídas de una palabra secreta de entre 3 y 7 letras) y debe formar palabras válidas con ellas.

- Las palabras pueden ser:
  - **Palabras ocultas**: aparecen en la pantalla como casillas vacías. Al acertarlas se revelan y desaparecen de la lista de palabras por descubrir.
  - **Soluciones posibles**: palabras válidas que se pueden formar con las letras, pero que no están ocultas. Al introducirlas se obtiene un **bonus**.
- Cada **5 bonuses** el jugador puede gastar 5 para pedir una **ayuda**: se revela la primera letra de una palabra oculta aún no descubierta.
- Funcionalidades adicionales:
  - Botón **Shuffle**: reordena las letras disponibles.
  - Botón **Reset**: reinicia la partida con una nueva palabra y nuevas letras, cambiando también el color de la interfaz.
  - Botón **Bonus**: muestra un diálogo con las palabras encontradas y el total posible.

## Uso de hashing y algoritmos

La implementación hace un uso intensivo de estructuras de datos eficientes:

- `HashMap<String, String>` para mapear palabras sin acentos a palabras con acentos.
- `HashMap<Integer, HashSet<String>>` para agrupar palabras por longitud.
- `HashMap<Integer, HashSet<String>>` para las soluciones posibles por longitud.
- `HashMap<String, Integer>` para las palabras ocultas y su posición en pantalla.
- `TreeMap<String, Integer>` para mantener las palabras encontradas ordenadas alfabéticamente.
- `HashMap<Character, Integer>` para contar apariciones de letras y comprobar si una palabra se puede formar con las letras disponibles.

El algoritmo de selección de palabras ocultas garantiza que haya al menos una palabra de cada longitud posible (desde 3 hasta la longitud de la palabra secreta), priorizando las palabras de 3 letras.

## Estructura del repositorio

```text
.
├── README.md
└── ZenWord2/
    ├── app/
    │   └── src/
    │       └── main/
    │           ├── java/com/zen/zenword/
    │           │   └── MainActivity.java
    │           └── res/
    │               ├── drawable/
    │               ├── layout/
    │               ├── raw/
    │               │   ├── catdic.txt
    │               │   └── paraules2.dic
    │               └── values/
    ├── build.gradle.kts
    ├── settings.gradle.kts
    └── gradle/
```

## Requisitos y ejecución

1. Abrir el proyecto `ZenWord2/` con **Android Studio**.
2. Sincronizar Gradle.
3. Ejecutar en un emulador o dispositivo Android (API mínima según configuración del proyecto: 24, target 34).

El diccionario se carga automáticamente desde `res/raw/paraules2.dic` al iniciar la aplicación.

## Tecnologías

- **Java**
- **Android Studio** (y SDK de Android)