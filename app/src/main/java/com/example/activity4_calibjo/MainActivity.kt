package com.example.activity4_calibjo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge // Import this
import androidx.compose.foundation.layout.Box // Import this
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding // Import this
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.activity4_calibjo.ui.GameScreen
import com.example.activity4_calibjo.ui.theme.Activity4CalibjoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Call this before setContent
        // This configures the app to handle edge-to-edge display
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)
        setContent {
            Activity4CalibjoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Wrap your GameScreen in a Box with safeDrawingPadding
                    Box(modifier = Modifier.safeDrawingPadding()) {
                        GameScreen()
                    }
                }
            }
        }
    }
}