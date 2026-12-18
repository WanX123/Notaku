package com.example.notaku

import android.app.Application

class NotaKuApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotifikasiStok.buatChannel(this)
    }
}
