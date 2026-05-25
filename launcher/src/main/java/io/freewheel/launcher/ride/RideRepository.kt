package io.freewheel.launcher.ride

import android.content.Context
import io.freewheel.launcher.data.RideDatabase
import io.freewheel.launcher.data.RideRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RideRepository(context: Context) {

    private val db = RideDatabase.getInstance(context)

    fun getRecentRides(profileId: Int): Flow<List<RideRecord>> = db.rideDao().getRecentRides(profileId)

    fun getAllRides(profileId: Int): Flow<List<RideRecord>> = db.rideDao().getAllRides(profileId)

    suspend fun clearHistoryForProfile(profileId: Int) {
        withContext(Dispatchers.IO) {
            db.rideDao().clearHistoryForProfile(profileId)
        }
    }

    suspend fun insert(ride: RideRecord): Long {
        return withContext(Dispatchers.IO) {
            db.rideDao().insert(ride)
        }
    }

    suspend fun deleteById(id: Long) {
        withContext(Dispatchers.IO) {
            db.rideDao().deleteById(id)
        }
    }

    // --- UPDATED: Pass profileId so it counts rides for the specific user ---
    suspend fun count(profileId: Int): Int {
        return withContext(Dispatchers.IO) {
            db.rideDao().count(profileId)
        }
    }

    fun exportCsv(rides: List<RideRecord>): String {
        if (rides.isEmpty()) return "No rides to export."
        val builder = java.lang.StringBuilder()
        builder.append("Start Time,Duration (s),Distance (mi),Calories,Avg Power (W),Max Power (W),Avg RPM,Avg Resistance,Avg Heart Rate\n")
        for (ride in rides) {
            val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(ride.startTime))
            builder.append("$date,${ride.durationSeconds},${ride.distanceMiles},${ride.calories},${ride.avgPowerWatts},${ride.maxPowerWatts},${ride.avgRpm},${ride.avgResistance},${ride.avgHeartRate}\n")
        }
        return builder.toString()
    }
}