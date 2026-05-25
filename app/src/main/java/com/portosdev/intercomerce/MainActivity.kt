package com.portosdev.intercomerce

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.portosdev.intercomerce.presentation.navigation.AppNavHost
import com.portosdev.intercomerce.presentation.ui.theme.InterComerceTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InterComerceTheme(dynamicColor = false) {
                AppNavHost()
            }
        }
    }
}
