package com.mindmatrix.aksharadeeptutor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import com.mindmatrix.aksharadeeptutor.ui.navigation.AppNavigation
import com.mindmatrix.aksharadeeptutor.ui.theme.AksharaDeepTutorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as AksharaDeepApp
        val container = app.container

        setContent {
            AksharaDeepTutorTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(container = container)
                }
            }
        }
    }
}
