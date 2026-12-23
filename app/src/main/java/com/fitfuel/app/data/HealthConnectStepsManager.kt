package com.fitfuel.app.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class HealthConnectStatus {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE
}

/**
 * Real Google Fit / Samsung Health / Fitbit step sync via Android Health Connect.
 * Uses HealthConnectClient.aggregate(StepsRecord.COUNT_TOTAL) so steps from multiple
 * apps or watches are deduplicated properly instead of double-counted.
 */
object HealthConnectStepsManager {
    val readStepsPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class)
    )

    fun status(context: Context): HealthConnectStatus {
        return try {
            when (HealthConnectClient.getSdkStatus(context.applicationContext)) {
                HealthConnectClient.SDK_AVAILABLE -> HealthConnectStatus.AVAILABLE
                HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectStatus.UPDATE_REQUIRED
                else -> HealthConnectStatus.UNAVAILABLE
            }
        } catch (_: Exception) {
            HealthConnectStatus.UNAVAILABLE
        }
    }

    suspend fun hasPermission(context: Context): Boolean {
        if (status(context) != HealthConnectStatus.AVAILABLE) return false
        return try {
            val client = HealthConnectClient.getOrCreate(context.applicationContext)
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(readStepsPermissions)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Reads deduplicated daily step counts for the last 7 days (oldest → today).
     * Returns map of "yyyy-MM-dd" to total steps.
     */
    suspend fun readLast7DaysSteps(context: Context): Map<String, Int>? {
        if (status(context) != HealthConnectStatus.AVAILABLE) return null
        return try {
            val client = HealthConnectClient.getOrCreate(context.applicationContext)
            val granted = client.permissionController.getGrantedPermissions()
            if (!granted.containsAll(readStepsPermissions)) return null

            val zone = ZoneId.systemDefault()
            val fmt = DateTimeFormatter.ISO_LOCAL_DATE
            val today = LocalDate.now()
            val result = linkedMapOf<String, Int>()
            for (offset in 6 downTo 0) {
                val date = today.minusDays(offset.toLong())
                val start = date.atStartOfDay(zone).toInstant()
                val end = date.plusDays(1).atStartOfDay(zone).toInstant()
                val response = client.aggregate(
                    AggregateRequest(
                        metrics = setOf(StepsRecord.COUNT_TOTAL),
                        timeRangeFilter = TimeRangeFilter.between(start, end)
                    )
                )
                val count = (response[StepsRecord.COUNT_TOTAL] ?: 0L).coerceIn(0L, 200_000L).toInt()
                result[date.format(fmt)] = count
            }
            result
        } catch (_: Exception) {
            null
        }
    }
}
