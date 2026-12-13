package com.nixelapps.offlineinterviewassistant.ui.study

import android.content.Context
import android.net.Uri
import java.io.BufferedReader
import java.io.InputStreamReader

class SafFileManager(private val context: Context) {

    fun readTextFromUri(uri: Uri?): Pair<String, String>? {
        if (uri == null) return null // User cancelled SAF picker quietly

        return try {
            val fileName = getFileNameFromUri(uri) ?: "imported_notes.md"
            val contentBuilder = StringBuilder()
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        contentBuilder.append(line).append("\n")
                        line = reader.readLine()
                    }
                }
            }
            Pair(fileName, contentBuilder.toString())
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun getFileNameFromUri(uri: Uri): String? {
        var name: String? = null
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    name = it.getString(nameIndex)
                }
            }
        }
        return name
    }
}
