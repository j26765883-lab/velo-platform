package io.freewheel.launcher.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MultiProfileDatabaseTest {

    private lateinit var db: RideDatabase
    private lateinit var rideDao: RideDao
    private lateinit var userDao: UserProfileDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Use an in-memory database so tests don't affect real app data on the device
        db = Room.inMemoryDatabaseBuilder(context, RideDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        rideDao = db.rideDao()
        userDao = db.userProfileDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testRideDataIsSeparatedByUser() = runBlocking {
        // 1. Create two separate profiles
        val aliceId = userDao.upsert(UserProfile(id = 0, displayName = "Alice")).toInt()
        val bobId = userDao.upsert(UserProfile(id = 0, displayName = "Bob")).toInt()

        // 2. Insert rides for both users
        rideDao.insert(RideRecord(profileId = aliceId, durationSeconds = 300, calories = 50))
        rideDao.insert(RideRecord(profileId = bobId, durationSeconds = 600, calories = 100))
        rideDao.insert(RideRecord(profileId = bobId, durationSeconds = 900, calories = 150))

        // 3. Verify Alice only sees her 1 ride
        val aliceRides = rideDao.getRecentRides(aliceId).first()
        assertEquals("Alice should only have 1 ride", 1, aliceRides.size)
        assertEquals(300, aliceRides[0].durationSeconds)

        // 4. Verify Bob only sees his 2 rides
        val bobRides = rideDao.getRecentRides(bobId).first()
        assertEquals("Bob should have 2 rides", 2, bobRides.size)
    }

    @Test
    fun testClearHistoryOnlyAffectsTargetProfile() = runBlocking {
        // 1. Create two separate profiles
        val aliceId = userDao.upsert(UserProfile(id = 0, displayName = "Alice")).toInt()
        val bobId = userDao.upsert(UserProfile(id = 0, displayName = "Bob")).toInt()

        // 2. Insert rides for both users
        rideDao.insert(RideRecord(profileId = aliceId, durationSeconds = 300))
        rideDao.insert(RideRecord(profileId = bobId, durationSeconds = 600))

        // 3. Alice clears her history
        rideDao.clearHistoryForProfile(aliceId)

        // 4. Verify Alice's history is empty
        val aliceRidesAfterDelete = rideDao.getAllRides(aliceId).first()
        assertTrue("Alice's rides should be deleted", aliceRidesAfterDelete.isEmpty())

        // 5. CRITICAL: Verify Bob's history is totally untouched!
        val bobRidesAfterDelete = rideDao.getAllRides(bobId).first()
        assertEquals("Bob's rides MUST NOT be deleted", 1, bobRidesAfterDelete.size)
        assertEquals(600, bobRidesAfterDelete[0].durationSeconds)
    }

    @Test
    fun testRideCountIsProfileSpecific() = runBlocking {
        // 1. Create users
        val aliceId = userDao.upsert(UserProfile(id = 0, displayName = "Alice")).toInt()
        val bobId = userDao.upsert(UserProfile(id = 0, displayName = "Bob")).toInt()

        // 2. Insert uneven rides
        rideDao.insert(RideRecord(profileId = aliceId, durationSeconds = 100))
        rideDao.insert(RideRecord(profileId = bobId, durationSeconds = 200))
        rideDao.insert(RideRecord(profileId = bobId, durationSeconds = 300))

        // 3. Verify counts are strictly isolated
        assertEquals("Alice should have exactly 1 ride counted", 1, rideDao.count(aliceId))
        assertEquals("Bob should have exactly 2 rides counted", 2, rideDao.count(bobId))
    }

    @Test
    fun testProfileUpdateModifiesExistingRow() = runBlocking {
        // 1. Create a user
        val aliceId = userDao.upsert(UserProfile(id = 0, displayName = "Alice", weightLbs = 150)).toInt()

        // 2. Update the user (using the specific ID returned above)
        userDao.upsert(UserProfile(id = aliceId, displayName = "Alice Updated", weightLbs = 145))

        // 3. Fetch all profiles
        val profiles = userDao.getAllProfiles().first()

        // 4. Verify we still only have 1 profile total, and the data changed
        assertEquals("There should still only be 1 profile in the DB", 1, profiles.size)
        assertEquals("Name should be updated", "Alice Updated", profiles[0].displayName)
        assertEquals("Weight should be updated", 145, profiles[0].weightLbs)
    }

    @Test
    fun testDeleteProfileOnlyRemovesTarget() = runBlocking {
        // 1. Create users
        val aliceId = userDao.upsert(UserProfile(id = 0, displayName = "Alice")).toInt()
        val bobId = userDao.upsert(UserProfile(id = 0, displayName = "Bob")).toInt()

        // 2. Delete Alice
        userDao.deleteProfile(aliceId)

        // 3. Fetch remaining profiles
        val profiles = userDao.getAllProfiles().first()

        // 4. Verify Bob is the only one left
        assertEquals("Only one profile should remain", 1, profiles.size)
        assertEquals("Bob should be the surviving profile", "Bob", profiles[0].displayName)
    }

    @Test
    fun testRecentRidesOrderingAndLimit() = runBlocking {
        val aliceId = userDao.upsert(UserProfile(id = 0, displayName = "Alice")).toInt()

        // Insert rides out of chronological order
        rideDao.insert(RideRecord(profileId = aliceId, startTime = 1000L, durationSeconds = 10)) // Oldest
        rideDao.insert(RideRecord(profileId = aliceId, startTime = 3000L, durationSeconds = 30)) // Newest
        rideDao.insert(RideRecord(profileId = aliceId, startTime = 2000L, durationSeconds = 20)) // Middle

        // Fetch top 2 recent rides
        val recent = rideDao.getRecentRides(aliceId, limit = 2).first()

        // Verify it respected the limit and grabbed the newest ones first
        assertEquals("Should respect the limit of 2", 2, recent.size)
        assertEquals("First ride should be the newest (3000L)", 30, recent[0].durationSeconds)
        assertEquals("Second ride should be the middle (2000L)", 20, recent[1].durationSeconds)
    }
}