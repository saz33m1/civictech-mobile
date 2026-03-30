package com.civictechtoday.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.civictechtoday.app.media.PlaybackController
import com.civictechtoday.app.presentation.navigation.CivicTechNavHost
import com.civictechtoday.app.presentation.theme.CivicTechTodayTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var playbackController: PlaybackController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CivicTechTodayTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CivicTechNavHost(playbackController = playbackController)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        playbackController.release()
    }
}
