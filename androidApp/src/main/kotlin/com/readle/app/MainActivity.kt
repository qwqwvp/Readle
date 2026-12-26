package com.readle.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.readle.app.di.appModule
import com.readle.app.ui.theme.ReadleTheme
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Initialize Koin
        startKoin {
            androidContext(this@MainActivity)
            modules(appModule)
        }

        // Initialize ArchiveProvider with books directory (lazy — after Koin is ready)
        java.io.File(filesDir, "books").let { booksDir ->
            if (booksDir.exists() || booksDir.mkdirs()) {
                // ArchiveProvider will auto-discover books on first access
                // via extractBook() → discoverBooks() if map is empty
            }
        }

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
