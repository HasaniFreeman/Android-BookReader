package com.example.mobile_dev_project.ui.tts

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.tts.TtsState
import com.example.mobile_dev_project.ui.viewmodel.TtsViewModel

@Composable
fun TtsControlBar(
    viewModel: TtsViewModel,
    modifier: Modifier = Modifier
) {
    val ttsState by viewModel.ttsState.collectAsState()
    val rate by viewModel.speechRate.collectAsState()
    val pitch by viewModel.pitch.collectAsState()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tts_control_bar"),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            // State label
            val stateText = when (val state = ttsState) {
                is TtsState.Playing -> stringResource(R.string.tts_playing)
                is TtsState.Paused -> stringResource(R.string.tts_paused)
                is TtsState.Preparing -> stringResource(R.string.tts_preparing)
                is TtsState.Stopped -> stringResource(R.string.tts_stopped)
                is TtsState.Error -> "${stringResource(R.string.tts_error)}: ${state.message}"
                else -> stringResource(R.string.tts_idle)
            }
            val isError = ttsState is TtsState.Error
            
            Text(
                text = stateText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.play() },
                    modifier = Modifier.testTag("tts_play_button")
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.tts_play)
                    )
                }

                IconButton(
                    onClick = { viewModel.pause() },
                    modifier = Modifier.testTag("tts_pause_button")
                ) {
                    Icon(
                        Icons.Default.Pause,
                        contentDescription = stringResource(R.string.tts_pause)
                    )
                }

                IconButton(
                    onClick = { viewModel.stop() },
                    modifier = Modifier.testTag("tts_stop_button")
                ) {
                    Icon(
                        Icons.Default.Stop,
                        contentDescription = stringResource(R.string.tts_stop)
                    )
                }
            }

            // Rate slider
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.tts_rate, "%.2f".format(rate)),
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = rate,
                    onValueChange = { viewModel.setRate(it) },
                    valueRange = 0.5f..2.0f,
                    modifier = Modifier.testTag("tts_rate_slider")
                )
            }

            // Pitch slider
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.tts_pitch, "%.2f".format(pitch)),
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = pitch,
                    onValueChange = { viewModel.setPitch(it) },
                    valueRange = 0.5f..2.0f,
                    modifier = Modifier.testTag("tts_pitch_slider")
                )
            }
        }
    }
}

