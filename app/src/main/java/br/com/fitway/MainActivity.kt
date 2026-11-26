package br.com.fitway

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.fitway.ui.navigation.FitWayRoot
import br.com.fitway.ui.theme.FitWayTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitWayTheme {
                FitWayRoot()
            }
        }
    }
}
