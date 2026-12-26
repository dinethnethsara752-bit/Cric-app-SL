package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.CricketDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.CricketRemoteDataSource
import com.example.data.repository.CricketRepository
import com.example.ui.navigation.LankaScoreApp
import com.example.ui.theme.LankaScoreTheme
import com.example.ui.viewmodel.ScoreboardViewModel

class MainActivity : ComponentActivity() {

    private lateinit var preferencesRepository: UserPreferencesRepository
    private lateinit var cricketRepository: CricketRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = CricketDatabase.getInstance(applicationContext)
        preferencesRepository = UserPreferencesRepository(applicationContext)
        cricketRepository = CricketRepository(
            remoteDataSource = CricketRemoteDataSource(),
            cricketDao = db.cricketDao(),
            preferencesRepository = preferencesRepository
        )

        setContent {
            val scoreboardViewModel: ScoreboardViewModel = viewModel(
                factory = ScoreboardViewModel.Factory(
                    repository = cricketRepository,
                    preferencesRepository = preferencesRepository
                )
            )
            val uiState by scoreboardViewModel.uiState.collectAsStateWithLifecycle()

            LankaScoreTheme(themeMode = uiState.preferences.themeMode) {
                LankaScoreApp(
                    scoreboardViewModel = scoreboardViewModel,
                    repository = cricketRepository,
                    cricketDao = db.cricketDao()
                )
            }
        }
    }
}
