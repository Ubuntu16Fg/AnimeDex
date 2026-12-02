# AnimeDex

App Android en Kotlin y Jetpack Compose con un catálogo de 9.999 anime. Usa **Room** para consultar la base de datos SQLite y **DataStore** para guardar los ajustes del usuario y sus favoritos.

## Cuestiones

**1. ¿Por qué los géneros están en una tabla aparte conectada con `anime_genre` y no en una columna de texto dentro de `anime`? Pon un ejemplo de consulta que sería difícil con la columna de texto.**
Porque un anime tiene varios géneros y cada género está en muchos anime (relación N:M). Si los metiéramos todos en una columna de texto repetiríamos datos sin necesidad y no podríamos usar claves foráneas ni índices. Por ejemplo, si guardamos `"Action, Live Action"` como texto, sería difícil buscar solo los anime de `"Action"` con un `LIKE` sin que se cuelen por error los de `"Live Action"`.

**2. ¿Qué ocurre al abrir la app por primera vez con `createFromAsset` y por qué el segundo arranque es más rápido?**
La primera vez que se abre la app, Room copia el archivo `anime.db` (unos 26 MB) desde `assets` a la memoria interna del móvil y comprueba que las tablas coincidan con nuestras entidades. El segundo arranque es mucho más rápido porque el archivo ya está copiado en el dispositivo y Room solo tiene que abrirlo directamente.

**3. Los favoritos están en DataStore. Defiende esa decisión y después defiende la contraria (una tabla en Room). ¿Con cuál te quedarías si el usuario pudiera tener miles de favoritos?**
Guardar los favoritos en DataStore viene muy bien cuando son pocos porque es rápido, ocupa muy poco y evita crear tablas extra en una base de datos que viene ya hecha. En cambio, usar una tabla en Room sería mejor si quisiéramos guardar más datos de cada favorito (como la fecha o una nota) y cruzarlos directamente con `JOIN`. Si el usuario tuviera miles de favoritos me quedaría con **Room**, porque DataStore carga todo el archivo de preferencias de golpe en memoria y SQLite maneja mucho mejor miles de registros.

**4. Los estudios `add some` y `None found` son datos basura. Propón dos formas de tratarlos y di en qué capa harías cada una: en el script SQL, en el DAO o en la interfaz.**
La primera opción sería borrarlos directamente en el **script SQL** antes de empaquetar la base de datos, ya que así limpiamos el origen y no aparecen en ningún sitio. La segunda opción sería filtrarlos en el **DAO** añadiendo `WHERE company.name NOT IN ('add some', 'None found')` en las consultas, para que si no podemos modificar el `.db` original, esos datos nunca lleguen a la pantalla.