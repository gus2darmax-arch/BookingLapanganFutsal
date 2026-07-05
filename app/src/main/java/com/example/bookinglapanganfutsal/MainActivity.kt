package com.example.bookinglapanganfutsal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.bookinglapanganfutsal.ui.navigation.BookingNavGraph
import com.example.bookinglapanganfutsal.ui.theme.BookingLapanganFutsalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val application = application as BookingApplication
        setContent {
            BookingLapanganFutsalTheme {
                BookingNavGraph(
                    application = application,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
