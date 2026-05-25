package io.freewheel.launcher.data

import android.database.Cursor
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RideDao {
    @Insert
    suspend fun insert(ride: RideRecord): Long

    // --- UPDATED: Only get rides for the active user ---
    @Query("SELECT * FROM rides WHERE profileId = :profileId ORDER BY startTime DESC LIMIT :limit")
    fun getRecentRides(profileId: Int, limit: Int = 5): Flow<List<RideRecord>>

    @Query("SELECT * FROM rides WHERE profileId = :profileId ORDER BY startTime DESC")
    fun getAllRides(profileId: Int): Flow<List<RideRecord>>

    @Query("SELECT * FROM rides ORDER BY startTime DESC")
    fun getAllRidesCursor(): Cursor

    @Query("SELECT * FROM rides WHERE id = :id")
    fun getRideCursor(id: Long): Cursor

    @Query("DELETE FROM rides WHERE id = :id")
    suspend fun deleteById(id: Long)

    // --- REPLACED deleteAll() WITH THIS ---
    @Query("DELETE FROM rides WHERE profileId = :profileId")
    suspend fun clearHistoryForProfile(profileId: Int)

    // Optional: Keep this if you ever want a "Factory Reset" button
    @Query("DELETE FROM rides")
    suspend fun nukeEntireDatabase()

    @Query("SELECT COUNT(*) FROM rides WHERE profileId = :profileId")
    suspend fun count(profileId: Int): Int
}