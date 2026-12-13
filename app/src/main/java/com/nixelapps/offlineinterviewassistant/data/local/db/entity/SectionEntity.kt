package com.nixelapps.offlineinterviewassistant.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sections",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["document_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["document_id"])]
)
data class SectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "document_id")
    val documentId: Long,
    @ColumnInfo(name = "heading_title")
    val headingTitle: String,
    @ColumnInfo(name = "heading_level")
    val headingLevel: Int,
    @ColumnInfo(name = "section_order")
    val sectionOrder: Int,
    @ColumnInfo(name = "content_body")
    val contentBody: String
)
