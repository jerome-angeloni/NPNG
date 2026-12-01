package com.npng.app.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.npng.app.R
import com.npng.app.data.Exercise
import com.npng.app.ui.components.AssetImage

@Composable
fun ExerciseSelectionScreen(
    uiState: ExerciseSelectionUiState,
    onToggleExercise: (Int) -> Unit,
    onNext: () -> Unit,
) {
    Scaffold(
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.selected_count, uiState.selectedIds.size),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = onNext,
                        enabled = uiState.canStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.next_button),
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
                .padding(innerPadding),
        ) {
            Text(
                text = stringResource(R.string.select_exercises_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp),
            )
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(items = uiState.exercises, key = { it.id }) { exercise ->
                    val order = uiState.selectedIds.indexOf(exercise.id)
                    ExerciseRow(
                        exercise = exercise,
                        selectionOrder = if (order >= 0) order + 1 else null,
                        onToggle = { onToggleExercise(exercise.id) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun ExerciseRow(
    exercise: Exercise,
    selectionOrder: Int?,
    onToggle: () -> Unit,
) {
    val selected = selectionOrder != null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = selected, onCheckedChange = null)
        AssetImage(
            assetPath = exercise.thumbnail,
            contentDescription = null,
            modifier = Modifier
                .padding(start = 8.dp)
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp)),
        )
        Text(
            text = exercise.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp),
        )
        if (selectionOrder != null) {
            Text(text = "#$selectionOrder", style = MaterialTheme.typography.titleMedium)
        }
    }
}
