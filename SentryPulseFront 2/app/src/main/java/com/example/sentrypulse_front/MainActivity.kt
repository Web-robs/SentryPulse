package com.example.sentrypulse_front

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.sentrypulse_front.ui.theme.SentryPulseFrontTheme
import com.example.sentrypulse_front.viewmodel.AuthViewModel

class MainActivity : AppCompatActivity() {
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SentryPulseFrontTheme {
                SentryPulseNavGraph(authViewModel = authViewModel)
            }
        }
    }
}
