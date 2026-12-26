package com.readle.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.readle.app.data.ArchiveProvider
import com.readle.app.di.appModule
import com.readle.app.ui.theme.ReadleTheme
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

class MainActivity : ComponentActivity(), KoinComponent {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Initialize Koin
        startKoin {
            androidContext(this@MainActivity)
            modules(appModule)
        }

        // Initialize ArchiveProvider with books directory
        val archiveProvider = get<ArchiveProvider>()
        archiveProvider.setBooksDir(java.io.File(filesDir, "books"))

        setContent {
            ReadleTheme {
                App()
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    ReadleTheme {
        App()
    }
}
