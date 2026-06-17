package com.renatabartashevich.purecycle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.renatabartashevich.purecycle.presentation.PureCycleApp
import com.renatabartashevich.purecycle.ui.theme.PureCycleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PureCycleTheme {
                PureCycleApp()
            }
        }
    }
}

