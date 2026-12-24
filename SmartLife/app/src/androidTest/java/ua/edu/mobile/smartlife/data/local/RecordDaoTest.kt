package ua.edu.mobile.smartlife.data.local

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
class RecordDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var recordDao: RecordDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        recordDao = database.recordDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertAndObserveRecord() = runBlocking {
        val record = RecordEntity(
            id = 1L,
            type = "water",
            value = 500.0,
            note = "Morning water",
            dateTime = "2026-12-23"
        )

        recordDao.insert(record)

        val records = recordDao.observeRecords().first()

        assertEquals(1, records.size)
        assertEquals(record, records.first())
    }

    @Test
    fun observeByTypeReturnsOnlyMatchingRecords() = runBlocking {
        recordDao.insert(
            RecordEntity(1L, "water", 500.0, "Water", "2026-12-23")
        )
        recordDao.insert(
            RecordEntity(2L, "pulse", 75.0, "Pulse", "2026-12-23")
        )

        val records = recordDao.observeByType("water").first()

        assertEquals(1, records.size)
        assertEquals("water", records.first().type)
    }

    @Test
    fun searchByNoteFindsMatchingRecords() = runBlocking {
        recordDao.insert(
            RecordEntity(1L, "water", 500.0, "Morning water", "2026-12-23")
        )
        recordDao.insert(
            RecordEntity(2L, "pulse", 75.0, "Evening pulse", "2026-12-23")
        )

        val records = recordDao.searchByNote("Morning").first()

        assertEquals(1, records.size)
        assertEquals("Morning water", records.first().note)
    }

    @Test
    fun updateChangesExistingRecord() = runBlocking {
        val record = RecordEntity(
            1L, "water", 500.0, "Old note", "2026-12-23"
        )
        recordDao.insert(record)

        val updatedRecord = record.copy(
            value = 750.0,
            note = "Updated note"
        )
        recordDao.update(updatedRecord)

        val records = recordDao.observeRecords().first()

        assertEquals(updatedRecord, records.first())
    }

    @Test
    fun deleteByIdRemovesRecord() = runBlocking {
        recordDao.insert(
            RecordEntity(1L, "water", 500.0, "Water", "2026-12-23")
        )

        recordDao.deleteById(1L)

        val records = recordDao.observeRecords().first()

        assertTrue(records.isEmpty())
    }

    @Test
    fun insertAllAddsMultipleRecords() = runBlocking {
        val records = listOf(
            RecordEntity(1L, "water", 500.0, "Water", "2026-12-23"),
            RecordEntity(2L, "pulse", 75.0, "Pulse", "2026-12-23")
        )

        recordDao.insertAll(records)

        val result = recordDao.observeRecords().first()

        assertEquals(2, result.size)
    }
}