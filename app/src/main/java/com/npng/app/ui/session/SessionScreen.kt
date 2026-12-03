package com.npng.app.ui.session

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.npng.app.R
import com.npng.app.data.Exercise
import com.npng.app.ui.components.AssetImage
import com.npng.app.ui.components.preloadAsset

private const val FULL_IMAGE_SIZE_PX = 1248

/**
 * The training session: "Get ready!", then workout / rest alternating, then the finish screen.
 *
 * @param onPause called when the user taps PAUSE, opens the quit dialog or the app is stopped
 * @param onResume called when the user taps RESUME or cancels the quit dialog
 * @param onQuit leave a session in progress (after confirmation)
 * @param onFinishedExit leave the finish screen
 */
@Composable
fun SessionScreen(
    state: SessionUiState,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onQuit: () -> Unit,
    onFinishedExit: () -> Unit,
) {
    val finished = state.phase == SessionPhase.Finish

    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    // Stays paused after a phone call or a trip to the home screen until the user resumes.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { onPause() }

    val context = LocalContext.current
    val upcomingImage = state.upcomingExercise?.image
    LaunchedEffect(upcomingImage) {
        if (upcomingImage != null) preloadAsset(context, upcomingImage, FULL_IMAGE_SIZE_PX)
    }

    var showQuitDialog by remember { mutableStateOf(false) }
    var wasPausedBeforeDialog by remember { mutableStateOf(false) }

    val onBack = {
        if (finished) {
            onFinishedExit()
        } else {
            wasPausedBeforeDialog = state.isPaused
            onPause()
            showQuitDialog = true
        }
    }
    BackHandler(onBack = onBack)

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = {
                showQuitDialog = false
                if (!wasPausedBeforeDialog) onResume()
            },
            title = { Text(stringResource(R.string.session_quit_title)) },
            confirmButton = {
                TextButton(onClick = {
                    showQuitDialog = false
                    onQuit()
                }) { Text(stringResource(R.string.session_quit_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showQuitDialog = false
                    if (!wasPausedBeforeDialog) onResume()
                }) { Text(stringResource(R.string.session_quit_cancel)) }
            },
        )
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),
        ) {
            TopBar(
                countdown = if (finished) null else state.remainingSeconds,
                onBack = onBack,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                when (state.phase) {
                    SessionPhase.Start -> StartPhase()
                    is SessionPhase.Workout -> WorkoutPhase(state.currentExercise)
                    is SessionPhase.Rest -> RestPhase(state.upcomingExercise)
                    SessionPhase.Finish -> FinishPhase(state)
                }
            }

            if (!finished) {
                BottomBar(
                    progress = progressLabel(state),
                    isPaused = state.isPaused,
                    onPause = onPause,
                    onResume = onResume,
                )
            }
        }
    }
}

@Composable
private fun progressLabel(state: SessionUiState): String = when (val phase = state.phase) {
    SessionPhase.Start -> pluralStringResource(R.plurals.session_workouts_count, state.total, state.total)
    is SessionPhase.Workout -> stringResource(R.string.session_progress, phase.index + 1, state.total)
    is SessionPhase.Rest -> stringResource(R.string.session_progress, phase.nextIndex + 1, state.total)
    SessionPhase.Finish -> ""
}

@Composable
private fun TopBar(countdown: Int?, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.session_back),
            )
        }
        if (countdown != null) {
            Text(
                text = countdown.toString(),
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun BottomBar(
    progress: String,
    isPaused: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = progress,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        Button(
            onClick = if (isPaused) onResume else onPause,
            modifier = Modifier
                .widthIn(min = 140.dp)
                .height(56.dp),
        ) {
            Text(
                text = stringResource(if (isPaused) R.string.session_resume else R.string.session_pause),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun StartPhase() {
    Text(
        text = stringResource(R.string.session_get_ready),
        style = MaterialTheme.typography.displayMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun WorkoutPhase(exercise: Exercise?) {
    AssetImage(
        assetPath = exercise?.image,
        contentDescription = exercise?.name,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Fit,
        requestedSizePx = FULL_IMAGE_SIZE_PX,
    )
}

@Composable
private fun RestPhase(next: Exercise?) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(
            text = stringResource(R.string.session_rest),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        if (next != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.session_up_next),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AssetImage(
                assetPath = next.thumbnail,
                contentDescription = null,
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Text(
                text = next.name,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun FinishPhase(state: SessionUiState) {
    val messages = stringArrayResource(R.array.motivational_messages)
    val message = messages.getOrNull(state.messageIndex % messages.size.coerceAtLeast(1))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (message != null) {
            item {
                Text(
                    text = message,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                )
            }
        }
        item {
            Text(
                text = stringResource(R.string.session_finish_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            )
            HorizontalDivider()
        }
        itemsIndexed(items = state.exercises, key = { _, exercise -> exercise.id }) { index, exercise ->
            Text(
                text = "${index + 1}. ${exercise.name}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
            HorizontalDivider()
        }
    }
}
