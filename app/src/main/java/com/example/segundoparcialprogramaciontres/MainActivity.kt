package com.example.segundoparcialprogramaciontres

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.segundoparcialprogramaciontres.ui.navigation.AppNavigation
import com.example.segundoparcialprogramaciontres.ui.theme.SegundoParcialProgramacionTresTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SegundoParcialProgramacionTresTheme {
                AppNavigation()
            }
        }
    }
}
