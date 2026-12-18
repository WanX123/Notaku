package com.example.notaku

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.StokMenipisItem
import retrofit2.HttpException

class StokMenipisWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val session = SessionManager(applicationContext)
        if (session.token.isNullOrBlank() || session.notifStok != 1) return Result.success()
        if (!NotifikasiStok.bolehTampil(applicationContext)) return Result.success()

        return try {
            val res = RetrofitClient.api.getBarang(
                auth = session.bearerToken(),
                stokMenipis = 1
            )
            if (res.success) {
                val menipis = res.data.orEmpty().map {
                    StokMenipisItem(
                        idBarang = it.idBarang,
                        namaBarang = it.namaBarang,
                        stok = it.stok,
                        stokMinimum = it.stokMinimum,
                        satuan = it.satuan
                    )
                }
                NotifikasiStok.tampilkanStokMenipis(applicationContext, menipis)
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: HttpException) {
            if (e.code() == 401) Result.success() else Result.retry()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
