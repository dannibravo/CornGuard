package com.cornguard.app.data.repository

import com.cornguard.app.data.local.db.dao.FarmDao
import com.cornguard.app.data.local.db.entity.FarmEntity
import com.cornguard.app.data.model.Farm
import com.cornguard.app.data.model.UserProfile
import com.cornguard.app.location.Area
import com.cornguard.app.location.GeoPoint
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** In-memory stand-in for the Room table, with the same behaviour the sync relies on. */
private class FakeFarmDao : FarmDao {
    val rows = linkedMapOf<String, FarmEntity>()
    private val changes = MutableStateFlow(0)

    override suspend fun upsert(farm: FarmEntity) { rows[farm.localId] = farm; changes.value++ }
    override fun observeForOwner(uid: String?): Flow<List<FarmEntity>> = flowOf(forOwner(uid))
    override suspend fun getForOwner(uid: String?): List<FarmEntity> = forOwner(uid)
    override suspend fun getAllForSync(uid: String): List<FarmEntity> = rows.values.filter { it.ownerUid == uid }
    override suspend fun getById(localId: String): FarmEntity? = rows[localId]
    override suspend fun markUploaded(localId: String, cloudFarmId: String) {
        rows[localId]?.let { rows[localId] = it.copy(cloudFarmId = cloudFarmId, syncState = FarmEntity.SYNC_DONE, syncError = null) }
    }
    override suspend fun setSyncError(localId: String, error: String?) {
        rows[localId]?.let { rows[localId] = it.copy(syncError = error) }
    }
    override suspend fun markForDelete(localId: String) {
        rows[localId]?.let { rows[localId] = it.copy(syncState = FarmEntity.SYNC_DELETE) }
    }
    override suspend fun delete(localId: String) { rows.remove(localId) }
    override suspend fun claimUnowned(uid: String): Int {
        val unowned = rows.values.filter { it.ownerUid == null }
        unowned.forEach { rows[it.localId] = it.copy(ownerUid = uid) }
        return unowned.size
    }
    override fun observeUnownedCount(): Flow<Int> = flowOf(rows.values.count { it.ownerUid == null })

    private fun forOwner(uid: String?) =
        rows.values.filter { it.ownerUid == uid && it.syncState != FarmEntity.SYNC_DELETE }
}

/** Fake server. [listResult] / [deleteError] let a test make the server fail. */
private class FakeFarmRemote : UserFarmRepository {
    var listResult: () -> List<Farm> = { emptyList() }
    var deleteError: Throwable? = null
    var nextCloudId = 1
    val deletedCloudIds = mutableListOf<String>()
    val createdClientIds = mutableListOf<String?>()

    override suspend fun getFarmsForUser(uid: String): List<Farm> = listResult()
    override suspend fun deleteFarm(farmId: String) {
        deleteError?.let { throw it }
        deletedCloudIds += farmId
    }
    override suspend fun createFarm(
        ownerUserId: String, farmNameOrLabel: String, barangay: String, municipality: String, province: String,
        latitude: Double?, longitude: Double?, clientId: String?, boundary: List<GeoPoint>?, areaSqM: Double?, recordedAt: Long?,
    ): String {
        createdClientIds += clientId
        return "cloud-${nextCloudId++}"
    }
    override fun observeFarmsForUser(uid: String): Flow<List<Farm>> = flowOf(emptyList())
    override suspend fun createUserProfile(uid: String, displayName: String, barangay: String, municipality: String, province: String) = Unit
    override suspend fun getUserProfile(uid: String): UserProfile? = null
    override suspend fun completeOnboarding() = Unit
    override fun observeUserProfile(uid: String): Flow<UserProfile?> = flowOf(null)
    override suspend fun updateUserProfile(uid: String, fields: Map<String, Any>) = Unit
}

class FarmRepositorySyncTest {

    private val uid = "user-1"
    private val square = listOf(GeoPoint(8.496, 124.617), GeoPoint(8.496, 124.618), GeoPoint(8.497, 124.6176))

    private fun syncedRow(localId: String, cloudId: String, name: String = "North field") = FarmEntity(
        localId = localId, ownerUid = uid, cloudFarmId = cloudId, name = name, barangay = "", municipality = "",
        province = "", latitude = 8.4965, longitude = 124.6175, boundaryJson = "[[8.496,124.617],[8.496,124.618],[8.497,124.6176]]",
        areaSqM = 7000.0, recordedAt = 1L, syncState = FarmEntity.SYNC_DONE,
    )

    private fun serverFarm(cloudId: String, clientId: String, name: String) = Farm(
        farmId = clientId, ownerUserId = uid, farmNameOrLabel = name, barangay = "", municipality = "", province = "",
        latitude = 8.4965, longitude = 124.6175, boundary = square, areaSqM = 7000.0, recordedAt = 1L, cloudFarmId = cloudId,
    )

    private fun repo(dao: FarmDao, remote: FakeFarmRemote) = FarmRepository(dao) { remote }

    @Test
    fun aFailedServerAnswerChangesNothing() = runBlocking {
        val dao = FakeFarmDao().apply { upsert(syncedRow("a", "cloud-a")) }
        val remote = FakeFarmRemote().apply { listResult = { throw IllegalStateException("You must be signed in.") } }

        val ok = repo(dao, remote).sync(uid)

        assertFalse("a failed request must report the sync as not finished", ok)
        assertNotNull("the synced farm must still be on the phone", dao.rows["a"])
    }

    @Test
    fun aSuccessfulEmptyAnswerDoesNotDeleteSyncedFarms() = runBlocking {
        val dao = FakeFarmDao().apply { upsert(syncedRow("a", "cloud-a")) }
        val remote = FakeFarmRemote() // signed in, server has no farms

        val ok = repo(dao, remote).sync(uid)

        assertTrue(ok)
        assertNotNull("an empty answer alone must never remove a farm", dao.rows["a"])
    }

    @Test
    fun serverFarmsAreAddedAndUpdated() = runBlocking {
        val dao = FakeFarmDao().apply { upsert(syncedRow("client-a", "cloud-a", name = "Old name")) }
        val remote = FakeFarmRemote().apply {
            listResult = { listOf(serverFarm("cloud-a", "client-a", "New name"), serverFarm("cloud-b", "client-b", "Other farm")) }
        }

        repo(dao, remote).sync(uid)

        assertEquals("New name", dao.rows["client-a"]?.name)
        assertEquals(2, dao.rows.size)
        assertEquals("cloud-b", dao.rows["client-b"]?.cloudFarmId)
        assertEquals(FarmEntity.SYNC_DONE, dao.rows["client-b"]?.syncState)
    }

    @Test
    fun aFarmRemovedInTheAppIsDeletedOnTheServerThenOnThePhone() = runBlocking {
        val dao = FakeFarmDao().apply { upsert(syncedRow("a", "cloud-a")) }
        val remote = FakeFarmRemote()
        val repository = repo(dao, remote)

        repository.removeFarm("a")
        assertEquals(FarmEntity.SYNC_DELETE, dao.rows["a"]?.syncState)
        repository.sync(uid)

        assertEquals(listOf("cloud-a"), remote.deletedCloudIds)
        assertNull("a confirmed removal leaves the phone", dao.rows["a"])
    }

    @Test
    fun aFailedServerRemovalKeepsTheFarmForANextTry() = runBlocking {
        val dao = FakeFarmDao().apply { upsert(syncedRow("a", "cloud-a")) }
        val remote = FakeFarmRemote().apply { deleteError = IllegalStateException("offline") }
        val repository = repo(dao, remote)

        repository.removeFarm("a")
        val ok = repository.sync(uid)

        assertFalse(ok)
        assertNotNull("the farm must stay until the server confirms the removal", dao.rows["a"])
        assertEquals("offline", dao.rows["a"]?.syncError)
    }

    @Test
    fun aPhoneFarmIsUploadedWithItsBoundaryAndMarkedSynced() = runBlocking {
        val dao = FakeFarmDao()
        val remote = FakeFarmRemote()
        val repository = repo(dao, remote)

        val farm = repository.recordFarm(uid, "Walked", Area("Lourdes", "Valencia City", "Bukidnon"), square)
        repository.sync(uid)

        assertEquals(listOf(farm.farmId), remote.createdClientIds)
        assertEquals("cloud-1", dao.rows[farm.farmId]?.cloudFarmId)
        assertEquals(FarmEntity.SYNC_DONE, dao.rows[farm.farmId]?.syncState)
        assertFalse(dao.rows[farm.farmId]?.boundaryJson.isNullOrBlank())
    }
}
