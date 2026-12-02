package com.example.animedex.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

// Clase de relación Anime + Lista de géneros
data class AnimeWithGenres(
    @Embedded val anime: AnimeEntity,
    @Relation(
        parentColumn = "anime_id",
        entityColumn = "genre_id",
        associateBy = Junction(
            value = AnimeGenreCrossRef::class,
            parentColumn = "anime_id",
            entityColumn = "genre_id"
        )
    )
    val genres: List<GenreEntity>
)

// Clase auxiliar para recoger el nombre del estudio y el total de anime
data class StudioCount(
    val name: String?,
    val count: Int
)

// Clase auxiliar para la pantalla de detalle
data class CharacterWithVoice(
    val name: String?,
    val imageUrl: String?,
    val role: String,
    val voiceActor: String?
)

@Dao
interface AnimeDao {

    // Métodos iniciales

    @Query("SELECT * FROM anime ORDER BY rank LIMIT :limit")
    fun topAnime(limit: Int): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE anime_id = :id")
    fun byId(id: Int): Flow<AnimeEntity?>

    @Transaction
    @Query("SELECT * FROM anime WHERE anime_id = :id")
    fun detail(id: Int): Flow<AnimeWithGenres?>

    // Las 7 consultas

    // 1. Buscar por título, ordenado por rank
    @Query("SELECT * FROM anime WHERE title LIKE '%' || :text || '%' ORDER BY rank")
    fun search(text: String): Flow<List<AnimeEntity>>

    // 2. Anime de un género
    @Query(
        """
        SELECT anime.* FROM anime
        INNER JOIN anime_genre ON anime.anime_id = anime_genre.anime_id
        INNER JOIN genre ON anime_genre.genre_id = genre.genre_id
        WHERE genre.name = :genreName
        ORDER BY anime.rank
    """
    )
    fun byGenre(genreName: String): Flow<List<AnimeEntity>>

    // 3. Anime con puntuación mínima
    @Query("SELECT * FROM anime WHERE score >= :minScore ORDER BY rank")
    fun byMinScore(minScore: Double): Flow<List<AnimeEntity>>

    // 4. Anime de un tipo
    @Query("SELECT * FROM anime WHERE type = :type ORDER BY rank")
    fun byType(type: String): Flow<List<AnimeEntity>>

    // 5. Anime sin número de episodios
    @Query("SELECT * FROM anime WHERE episodes IS NULL ORDER BY rank")
    fun withoutEpisodes(): Flow<List<AnimeEntity>>

    // 6. Los tres anime con más miembros
    @Query("SELECT * FROM anime ORDER BY members DESC LIMIT 3")
    fun topByMembers(): Flow<List<AnimeEntity>>

    // 7. Estudio con más anime
    @Query(
        """
        SELECT company.name AS name, COUNT(anime_company.anime_id) AS count
        FROM company
        INNER JOIN anime_company ON company.company_id = anime_company.company_id
        WHERE anime_company.role = 'Studio'
        GROUP BY company.company_id
        ORDER BY count DESC
        LIMIT 1
    """
    )
    fun topStudio(): Flow<StudioCount?>

    //Implementaciones del paso 6
    // Catálogo filtrado por título, puntuación mínima y orden dinámico
    @Query(
        """
        SELECT * FROM anime
        WHERE title LIKE '%' || :text || '%' AND score >= :minScore
        ORDER BY
            CASE WHEN :sort = 'SCORE' THEN score END DESC,
            CASE WHEN :sort = 'POPULARITY' THEN popularity END ASC,
            rank ASC
    """
    )
    fun searchFiltered(text: String, minScore: Double, sort: String): Flow<List<AnimeEntity>>

    // Lista de favoritos por conjunto de IDs
    @Query("SELECT * FROM anime WHERE anime_id IN (:ids) ORDER BY rank")
    fun getFavorites(ids: List<Int>): Flow<List<AnimeEntity>>

    // Implementaciones de la Parte 7
    // Estudio principal del anime
    @Query(
        """
        SELECT company.name FROM company
        INNER JOIN anime_company ON company.company_id = anime_company.company_id
        WHERE anime_company.anime_id = :animeId AND anime_company.role = 'Studio'
        LIMIT 1
    """
    )
    fun getStudio(animeId: Int): Flow<String?>

    // Personajes principales con su(s) actor(es) de voz agrupados por personaje
    @Query(
        """
        SELECT 
            c.name AS name,
            c.image_url AS imageUrl,
            ac.role AS role,
            GROUP_CONCAT(DISTINCT p.name) AS voiceActor
        FROM anime_character ac
        INNER JOIN character c ON ac.character_id = c.character_id
        LEFT JOIN character_voice_actor cva ON c.character_id = cva.character_id
        LEFT JOIN person p ON cva.person_id = p.person_id
        WHERE ac.anime_id = :animeId AND ac.role = 'Main'
        GROUP BY c.character_id
    """
    )
    fun getMainCharacters(animeId: Int): Flow<List<CharacterWithVoice>>
}