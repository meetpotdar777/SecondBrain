package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.BrainDatabase
import com.example.data.repository.BrainRepository
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.BrainViewModel
import com.example.ui.viewmodel.BrainViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room DB components
        val database = BrainDatabase.getDatabase(this)
        val repository = BrainRepository(database.brainDao())
        
        // Instantiate ViewModel
        val factory = BrainViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, factory)[BrainViewModel::class.java]

        // Warn regarding potential insecure key extraction as mandated under secrets management
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            Toast.makeText(
                this, 
                "Security Warning: Prototyping API keys are accessible inside compiling APK environment.",
                Toast.LENGTH_LONG
            ).show()
        }

        setContent {
            MyApplicationTheme {
                Surface {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}
