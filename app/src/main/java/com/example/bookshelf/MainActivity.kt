package com.example.bookshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.example.bookshelf.ui.BookShelfApp
import com.example.bookshelf.ui.BookViewModelFactory

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        val container = (application as BookShelfApplication).container
        val factory = BookViewModelFactory(container.repository)

        setContent{
            val windowSizeClass = calculateWindowSizeClass(this)
            MaterialTheme{
                BookShelfApp(
                    factory = factory,
                    widthSizeClass = windowSizeClass.widthSizeClass
                )
            }
        }
}

}