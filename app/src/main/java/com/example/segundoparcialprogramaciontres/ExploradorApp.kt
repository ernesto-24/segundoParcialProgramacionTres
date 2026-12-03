package com.example.segundoparcialprogramaciontres

import android.app.Application
import com.example.segundoparcialprogramaciontres.di.AppContainer

class ExploradorApp : Application() {

    lateinit var contenedor: AppContainer

    override fun onCreate() {
        super.onCreate()
        contenedor = AppContainer(this)
    }
}
