package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.database.NataDatabase
import com.example.data.repository.NataRepository
import com.example.ui.NataViewModel
import com.example.ui.NataViewModelFactory
import com.example.ui.screens.NataPrepDashboardScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Dynamic immersive background edge-to-edge mapping
        enableEdgeToEdge()
        
        // Instantiate the database & repositories
        val database = NataDatabase.getDatabase(applicationContext)
        val repository = NataRepository(database.nataDao())
        
        setContent {
            MyApplicationTheme {
                // Initialize the ViewModel using the standard Factory pattern
                val nataViewModel: NataViewModel = viewModel(
                    factory = NataViewModelFactory(repository)
                )
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NataPrepDashboardScreen(
                        viewModel = nataViewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
