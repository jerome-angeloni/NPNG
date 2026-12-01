package com.npng.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.npng.app.R
import com.npng.app.data.WorkoutSettings
import com.npng.app.ui.components.WheelPicker

@Composable
fun WorkoutSettingsScreen(
    settings: WorkoutSettings,
    onWorkSecondsChange: (Int) -> Unit,
    onRestSecondsChange: (Int) -> Unit,
    onGo: () -> Unit,
) {
    Scaffold(
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Button(
                        onClick = onGo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.go_button),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.workout_settings_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            )

            SettingPicker(
                title = stringResource(R.string.workout_time),
                value = settings.workSeconds,
                range = WorkoutSettings.WORK_RANGE,
                onValueChange = onWorkSecondsChange,
            )
            SettingPicker(
                title = stringResource(R.string.rest_time),
                value = settings.restSeconds,
                range = WorkoutSettings.REST_RANGE,
                onValueChange = onRestSecondsChange,
            )
        }
    }
}

@Composable
private fun SettingPicker(
    title: String,
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        val secondsFormat = stringResource(R.string.seconds_value)
        WheelPicker(
            value = value,
            range = range,
            onValueChange = onValueChange,
            label = { String.format(secondsFormat, it) },
        )
    }
}
