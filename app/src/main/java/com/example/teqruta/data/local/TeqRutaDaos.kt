package com.example.teqruta.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TrasladoDao {
    @Query("SELECT * FROM traslados ORDER BY id DESC")
    fun observarTodos(): Flow<List<TrasladoEntity>>

    @Query("SELECT * FROM traslados ORDER BY id DESC")
    suspend fun obtenerTodos(): List<TrasladoEntity>

    @Query("SELECT * FROM traslados WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): TrasladoEntity?

    @Query("SELECT * FROM traslados WHERE sincronizado = 0")
    suspend fun obtenerNoSincronizados(): List<TrasladoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(traslado: TrasladoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(traslados: List<TrasladoEntity>)

    @Query("UPDATE traslados SET estadoValidacion = :estado, observacionJefatura = :observacion WHERE id = :id")
    suspend fun actualizarValidacion(id: Long, estado: String, observacion: String)

    @Query("UPDATE traslados SET sincronizado = 1, remoteId = :remoteId WHERE id = :localId")
    suspend fun marcarSincronizado(localId: Long, remoteId: Long?)

    @Query("DELETE FROM traslados WHERE id = :id")
    suspend fun eliminarPorId(id: Long)

    @Query("SELECT COUNT(*) FROM traslados")
    suspend fun contar(): Int
}

@Dao
interface DestinoDao {
    @Query("SELECT * FROM destinos ORDER BY id ASC")
    fun observarTodos(): Flow<List<DestinoEntity>>

    @Query("SELECT * FROM destinos ORDER BY id ASC")
    suspend fun obtenerTodos(): List<DestinoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(destino: DestinoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(destinos: List<DestinoEntity>)

    @Query("DELETE FROM destinos WHERE id = :id")
    suspend fun eliminarPorId(id: Long)

    @Query("DELETE FROM destinos")
    suspend fun eliminarTodos()

    @Query("SELECT COUNT(*) FROM destinos")
    suspend fun contar(): Int
}

@Dao
interface VehiculoDao {
    @Query("SELECT * FROM vehiculos ORDER BY id ASC")
    fun observarTodos(): Flow<List<VehiculoEntity>>

    @Query("SELECT * FROM vehiculos ORDER BY id ASC")
    suspend fun obtenerTodos(): List<VehiculoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(vehiculos: List<VehiculoEntity>)

    @Query("DELETE FROM vehiculos")
    suspend fun eliminarTodos()

    @Query("SELECT COUNT(*) FROM vehiculos")
    suspend fun contar(): Int
}
