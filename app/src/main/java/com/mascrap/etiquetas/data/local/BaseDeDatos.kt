package com.mascrap.etiquetas.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.mascrap.etiquetas.domain.Etiqueta
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "etiquetas")
data class EtiquetaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val folio: String,
    val tipoMuestra: String,
    val origen: String,
    val analista: String,
    val fechaMillis: Long,
    val copias: Int,
)

fun EtiquetaEntity.aDominio() = Etiqueta(id, folio, tipoMuestra, origen, analista, fechaMillis, copias)

fun Etiqueta.aEntidad() = EtiquetaEntity(id, folio, tipoMuestra, origen, analista, fechaMillis, copias)

@Dao
interface EtiquetaDao {
    @Query("SELECT * FROM etiquetas ORDER BY fechaMillis DESC")
    fun observarTodas(): Flow<List<EtiquetaEntity>>

    @Insert
    suspend fun insertar(etiqueta: EtiquetaEntity): Long

    @Query("DELETE FROM etiquetas WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("SELECT folio FROM etiquetas WHERE folio LIKE 'M-%' ORDER BY id DESC LIMIT 1")
    suspend fun ultimoFolioAutomatico(): String?
}

@Database(entities = [EtiquetaEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun etiquetaDao(): EtiquetaDao
}
