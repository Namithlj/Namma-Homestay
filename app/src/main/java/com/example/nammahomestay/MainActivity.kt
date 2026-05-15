package com.example.nammahomestay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.nammahomestay.navigation.AppNavigation
import com.example.nammahomestay.ui.theme.NammaHomestayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NammaHomestayTheme {
                AppNavigation()
            }
        }
    }
}