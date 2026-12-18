package com.example.notaku

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.notaku.data.SessionManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object NotifikasiStokScheduler {

    const val WORK_NAME = "stok_menipis_harian"
    const val TAG = "stok_menipis"

    fun sync(context: Context, session: SessionManager) {
        if (session.token.isNullOrBlank() ||
            session.notifStok != 1 ||
            !NotifikasiStok.bolehTampil(context)
        ) {
            batalkan(context)
            return
        }
        enqueue(context, session, ExistingPeriodicWorkPolicy.UPDATE)
    }

    fun jadwalkanUlang(context: Context, session: SessionManager) {
        if (session.token.isNullOrBlank() ||
            session.notifStok != 1 ||
            !NotifikasiStok.bolehTampil(context)
        ) {
            batalkan(context)
            return
        }
        enqueue(context, session, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE)
    }

    fun batalkan(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private fun enqueue(
        context: Context,
        session: SessionManager,
        policy: ExistingPeriodicWorkPolicy
    ) {
        val request = PeriodicWorkRequestBuilder<StokMenipisWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(hitungJeda(session.jamNotifStok), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(TAG)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, policy, request)
    }

    private fun hitungJeda(jam: String): Long {
        val bagian = jam.trim().take(5).split(":")
        val jamInt = bagian.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
        val menitInt = bagian.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

        val sekarang = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, jamInt)
            set(Calendar.MINUTE, menitInt)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!target.after(sekarang)) {
            target.add(Calendar.DAY_OF_MONTH, 1)
        }
        return (target.timeInMillis - sekarang.timeInMillis).coerceAtLeast(0)
    }
}
