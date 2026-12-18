package com.example.notaku

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.StokMenipisItem

object NotifikasiStok {

    const val CHANNEL_ID = "stok_menipis"
    const val NOTIF_ID = 1002

    fun buatChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Peringatan Stok",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifikasi saat stok barang mencapai batas minimum"
        }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    fun bolehTampil(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun aktif(context: Context): Boolean =
        SessionManager(context).notifStok == 1 && bolehTampil(context)

    fun tampilkanStokMenipis(context: Context, items: List<StokMenipisItem>): Boolean {
        if (items.isEmpty() || !aktif(context)) return false

        val intent = Intent(context, KelolaBarangActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("filter_stok_menipis", true)
        }
        val pending = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val ringkas = if (items.size == 1) {
            "1 barang perlu diisi ulang"
        } else {
            "${items.size} barang perlu diisi ulang"
        }
        val detail = items.joinToString("\n") {
            "${it.namaBarang}: ${it.stok} ${it.satuan} (min. ${it.stokMinimum})"
        }

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stok_menipis)
            .setContentTitle("Stok Menipis")
            .setContentText(ringkas)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detail))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID, notif)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
