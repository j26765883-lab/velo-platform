package io.freewheel.launcher.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile")
    fun getAllProfiles(): Flow<List<UserProfile>>

    @Query("SELECT * FROM user_profile WHERE id = :profileId")
    fun getProfileById(profileId: Int): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfile): Long // Returns the generated ID

    @Query("DELETE FROM user_profile WHERE id = :profileId")
    suspend fun deleteProfile(profileId: Int)

    @Query("SELECT COUNT(*) FROM user_profile")
    suspend fun count(): Int
}
