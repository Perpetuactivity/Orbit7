package com.perpetuactivity.orbit7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.enableEdgeToEdge
import com.perpetuactivity.orbit7.ui.navigation.Orbit7NavGraph
import com.perpetuactivity.orbit7.ui.theme.Orbit7Theme
import com.perpetuactivity.orbit7.ui.theme.Orbit7Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Orbit7Theme {
                Orbit7NavGraph()
            }
        }
    }
}
