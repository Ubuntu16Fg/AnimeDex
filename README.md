# AnimeDex

App de Android en Kotlin con un catálogo de 9.999 anime. Usa Room para la base de datos y DataStore para guardar los ajustes y favoritos.

## Preguntas

**1. ¿Por qué los géneros están en una tabla aparte conectada con `anime_genre` y no en una columna de texto dentro de `anime`? Pon un ejemplo de consulta que sería difícil con la columna de texto.**

Como es una relación de muchos a muchos, tener los géneros en su propia tabla evita meter varios valores en un mismo campo y nos permite usar claves foráneas para asegurar que no haya géneros mal escritos o repetidos. Si estuvieran todos juntos separados por comas dentro de `anime`, hacer una consulta para contar cuántos anime tiene cada género (`GROUP BY` y `COUNT`) sería muy complicado en SQL, porque habría que ir separando las palabras de cada fila antes de poder contarlas.

**2. ¿Qué ocurre al abrir la app por primera vez con `createFromAsset` y por qué el segundo arranque es más rápido?**

Al iniciar la aplicación por primera vez, el sistema tiene que desempaquetar el fichero `anime.db` del APK, volcar los 26 MB en la ruta privada de bases de datos del teléfono y ejecutar la validación del esquema de Room para verificar que todas las tablas e índices coinciden. Una vez completado ese proceso inicial, el archivo ya queda persistido como una base de datos nativa en el sistema de archivos del móvil, por lo que en los siguientes inicios Room omite la copia y la validación inicial y se conecta al instante.

**3. Los favoritos están en DataStore. Defiende esa decisión y después defiende la contraria (una tabla en Room). ¿Con cuál te quedarías si el usuario pudiera tener miles de favoritos?**

Usar DataStore para los favoritos tiene sentido aquí porque solo guardamos una lista de IDs sueltos (es poco), de modo que es mucho más sencillo de montar y nos evita tener que alterar el esquema de una base de datos que ya viene prefabricada. En cambio, una tabla en Room sería mejor opción si quisiéramos guardar información extra de cada favorito, como la fecha en la que se añadió o una nota personal, o bien paginar los resultados directamente. Así, si se pudieran tener miles de favoritos me quedaría con **Room**, ya que DataStore lee y escribe todo el bloque de preferencias de golpe y SQLite está pensado para paginar y gestionar grandes volúmenes de filas sin saturar la memoria.

**4. Los estudios `add some` y `None found` son datos basura. Propón dos formas de tratarlos y di en qué capa harías cada una: en el script SQL, en el DAO o en la interfaz.**

Por un lado, una primera forma sería limpiar los datos en el **script SQL** antes de empaquetar la base de datos en la aplicación, eliminando esas filas de la tabla `company` y sus enlaces en `anime_company`, de modo que ninguna consulta futura las arrastre ni afecte a estadísticas como el estudio con más anime. Por otro lado, si preferimos conservar intacto el archivo `.db` original, la segunda opción sería filtrarlas directamente en el **DAO** añadiendo la condición `WHERE company.name NOT IN ('add some', 'None found')` en las consultas de estudios; así, la capa de datos devuelve `null` cuando solo existan esos registros y la pantalla los trata exactamente igual que un anime sin estudio asignado.
