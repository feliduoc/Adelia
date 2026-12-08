package com.example.grupo_5_biosur.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.grupo_5_biosur.ui.theme.Grupo_5_biosurTheme
import com.example.grupo_5_biosur.ui.viewmodel.AdeliaViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AdeliaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Grupo_5_biosurTheme {
                AdeliaApp(viewModel)
            }
        }
    }
}
