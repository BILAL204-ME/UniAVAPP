package com.bilal.moyennepro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.bilal.moyennepro.ui.theme.MoyenneProTheme
import com.bilal.moyennepro.ui.semester.SemesterScreen
import com.bilal.moyennepro.ui.semester.SemesterUiState
import com.bilal.moyennepro.ui.semester.SemesterViewModel
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoyenneProTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SemesterRoute()
                }
            }
        }
    }
}

@Composable
private fun SemesterRoute(
    viewModel: SemesterViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    SemesterScreen(
        state = state,
        onEvent = viewModel::onEvent,
        modifier = Modifier.fillMaxSize(),
    )
}