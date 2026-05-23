package edu.obu.stockviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import edu.obu.stockviewer.ui.StocksApp
import edu.obu.stockviewer.ui.theme.StockViewerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StockViewerTheme {
                StocksApp()
            }
        }
    }
}