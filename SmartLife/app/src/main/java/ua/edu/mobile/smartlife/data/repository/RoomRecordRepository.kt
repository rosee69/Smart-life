package ua.edu.mobile.smartlife.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import ua.edu.mobile.smartlife.data.auth.TokenCipher
import ua.edu.mobile.smartlife.data.local.RecordDao
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.data.model.HealthRecord
import ua.edu.mobile.smartlife.data.model.RecordType
import javax.inject.Inject

class RoomRecordRepository @Inject constructor(
    private val recordDao: RecordDao,
    private val tokenCipher: TokenCipher
) : RecordRepository {

    private val encryptedPrefix = "enc:"

    override fun observeRecords(): Flow<List<HealthRecord>> {
        return observeDecryptedRecords(recordDao.observeRecords())
    }

    override fun observeRecordsByType(type: RecordType?): Flow<List<HealthRecord>> {
        return if (type == null) {
            observeRecords()
        } else {
            observeDecryptedRecords(recordDao.observeByType(type.name))
        }
    }

    override fun searchRecords(query: String): Flow<List<HealthRecord>> {
        return observeRecords().map { records ->
            records.filter {
                it.note.contains(query, ignoreCase = true)
            }
        }
    }

    override suspend fun addRecord(record: HealthRecord) {
        recordDao.insert(record.toEntity())
    }

    override suspend fun updateRecord(record: HealthRecord) {
        recordDao.update(record.toEntity())
    }

    override suspend fun deleteRecord(id: Long) {
        recordDao.deleteById(id)
    }

    override suspend fun restoreRecord(record: HealthRecord, index: Int) {
        recordDao.insert(record.toEntity())
    }

    private fun observeDecryptedRecords(
        source: Flow<List<RecordEntity>>
    ): Flow<List<HealthRecord>> {
        return source
            .onEach { records ->
                records.filter { !it.note.startsWith(encryptedPrefix) }
                    .forEach { record ->
                        recordDao.update(
                            record.copy(
                                note = encryptNote(record.note)
                            )
                        )
                    }
            }
            .map { records ->
                records.map { it.toModel() }
            }
    }

    private fun encryptNote(note: String): String {
        return encryptedPrefix + tokenCipher.encrypt(note)
    }

    private fun decryptNote(note: String): String {
        return if (note.startsWith(encryptedPrefix)) {
            tokenCipher.decrypt(note.removePrefix(encryptedPrefix))
        } else {
            note
        }
    }

    private fun RecordEntity.toModel() = HealthRecord(
        id = id,
        type = RecordType.valueOf(type),
        value = value,
        note = decryptNote(note),
        dateTime = dateTime,
        latitude = latitude,
        longitude = longitude
    )

    private fun HealthRecord.toEntity() = RecordEntity(
        id = id,
        type = type.name,
        value = value,
        note = encryptNote(note),
        dateTime = dateTime,
        latitude = latitude,
        longitude = longitude
    )
}
