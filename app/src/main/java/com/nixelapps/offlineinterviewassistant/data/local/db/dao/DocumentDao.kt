package com.nixelapps.offlineinterviewassistant.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.DocumentEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.SectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSections(sections: List<SectionEntity>): List<Long>

    @Query("SELECT * FROM documents WHERE is_active = 1 ORDER BY imported_at DESC")
    fun getActiveDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE file_name = :fileName ORDER BY version_number DESC")
    fun getDocumentVersions(fileName: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE sha256_hash = :hash LIMIT 1")
    suspend fun getDocumentByHash(hash: String): DocumentEntity?

    @Query("SELECT MAX(version_number) FROM documents WHERE file_name = :fileName")
    suspend fun getMaxVersionNumber(fileName: String): Int?

    @Query("UPDATE documents SET is_active = 0 WHERE file_name = :fileName")
    suspend fun deactivatePreviousVersions(fileName: String)

    @Query("SELECT * FROM sections WHERE document_id = :documentId ORDER BY section_order ASC")
    fun getSectionsForDocument(documentId: Long): Flow<List<SectionEntity>>

    @Query("""
        SELECT s.* FROM sections s 
        INNER JOIN documents d ON s.document_id = d.id 
        WHERE d.is_active = 1 AND (s.heading_title LIKE '%' || :query || '%' OR s.content_body LIKE '%' || :query || '%')
    """)
    fun searchActiveSections(query: String): Flow<List<SectionEntity>>
}
