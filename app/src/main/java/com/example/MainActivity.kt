package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AcademyDatabase
import com.example.data.AcademyRepository
import com.example.ui.AcademyApp
import com.example.ui.AcademyViewModel
import com.example.ui.AcademyViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize our Room DB infrastructure & repository
        val database = AcademyDatabase.getDatabase(applicationContext)
        val repository = AcademyRepository(database.academyDao())
        
        // Retrieve our ViewModel with customized factory provider
        val viewModel = ViewModelProvider(
            this,
            AcademyViewModelFactory(repository)
        )[AcademyViewModel::class.java]

        setContent {
            MyApplicationTheme {
                AcademyApp(viewModel = viewModel)
            }
        }
    }
}
