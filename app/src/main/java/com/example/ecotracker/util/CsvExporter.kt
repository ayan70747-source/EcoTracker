package com.example.ecotracker.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.ecotracker.data.ActivityLog
import java.io.File

/** Builds a CSV of activity logs and shares it via an Android share sheet. */
object CsvExporter {

    fun buildCsv(logs: List<ActivityLog>): String {
        val header = "id,date,category,activityType,amount,unit,co2Kg"
        val rows = logs.joinToString("\n") { log ->
            listOf(
                log.id.toString(),
                DateUtils.formatDateTime(log.timestamp),
                log.categoryEnum.displayName,
                escape(log.activityType),
                log.amount.toString(),
                log.unit,
                String.format(java.util.Locale.US, "%.3f", log.co2Kg),
            ).joinToString(",")
        }
        return if (rows.isEmpty()) header else "$header\n$rows"
    }

    /** Writes the CSV to cache and returns a share Intent (or null if there's nothing to share). */
    fun createShareIntent(context: Context, logs: List<ActivityLog>): Intent? {
        if (logs.isEmpty()) return null
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "ecotrack_export.csv")
        file.writeText(buildCsv(logs))

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "EcoTrack activity export")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun escape(value: String): String =
        if (value.contains(',') || value.contains('"')) "\"${value.replace("\"", "\"\"")}\"" else value
}
