package com.campus.findit

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.campus.findit.navigation.FindItRootApp
import com.campus.findit.ui.theme.FindItTheme
import com.campus.findit.viewmodel.FindItViewModel
import com.campus.findit.viewmodel.FindItViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            )
        )

        val appContainer = (application as FindItApplication).container

        setContent {
            FindItTheme {
                val findItViewModel: FindItViewModel = viewModel(
                    factory = FindItViewModelFactory(appContainer)
                )
                FindItRootApp(viewModel = findItViewModel)
            }
        }
    }
}
