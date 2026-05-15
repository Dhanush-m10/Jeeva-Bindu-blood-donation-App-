package com.jeevabindu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.jeevabindu.app.ui.JeevaBinduApp
import com.jeevabindu.app.ui.theme.JeevaBinduTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JeevaBinduTheme {
                JeevaBinduApp()
            }
        }
    }
}
