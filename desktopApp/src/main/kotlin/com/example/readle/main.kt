package com.example.readle

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Readle",
    ) {
        MaterialTheme {
            App()
        }
    }
}

@Composable
fun App() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Readle — Android Comic Reader",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Desktop version — coming soon",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "Use androidApp module for the full experience",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
