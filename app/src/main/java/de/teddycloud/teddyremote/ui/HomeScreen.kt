package de.teddycloud.teddyremote.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forward30
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay30
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import coil.compose.AsyncImage
import de.teddycloud.teddyremote.model.BoxUiModel
import de.teddycloud.teddyremote.model.BoxVolume
import de.teddycloud.teddyremote.model.BedtimeRuntime
import de.teddycloud.teddyremote.model.LinkStatus
import de.teddycloud.teddyremote.model.PlaybackRuntime
import de.teddycloud.teddyremote.model.ResumeOffer
import de.teddycloud.teddyremote.model.WifiGateState
import de.teddycloud.teddyremote.model.userMessage
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: MainUiState,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onPlayback: (String, String) -> Unit,
    onSeek: (String, Int, Long) -> Unit,
    onResumePlayback: (String) -> Unit,
    onDeclineResume: (String) -> Unit,
    onRefreshPlaylist: (String) -> Unit,
    onVolume: (String, Int) -> Unit,
    onPing: (String) -> Unit,
    onBedtime: (String, Boolean, Int?) -> Unit,
    onSleep: (String) -> Unit,
    onBrightness: (String, Int) -> Unit,
    onBedtimeBrightness: (String, Int) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Übersicht")
                    Text(
                        state.connection.profileName ?: "Keine TeddyCloud",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            actions = {
                ConnectionAction(state, onConnect, onDisconnect)
            },
            windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        )

        when {
            state.profiles.activeProfile != null && state.connection.wifiGate != WifiGateState.AVAILABLE -> ConnectionEmptyState(
                title = if (state.connection.desiredConnected) "Verbindung pausiert" else "WLAN nicht verfügbar",
                detail = state.connection.wifiGate.userMessage,
                action = "Einstellungen",
                onAction = onOpenSettings,
            )
            !state.connection.desiredConnected -> ConnectionEmptyState(
                title = "Nicht verbunden",
                detail = "Wähle ein Profil und verbinde dich mit deiner TeddyCloud.",
                action = "Einstellungen",
                onAction = onOpenSettings,
            )
            !state.connection.isApiUsable -> ConnectionEmptyState(
                title = "TeddyCloud nicht erreichbar",
                detail = state.connection.message ?: "Verbindung wird hergestellt …",
                action = "Einstellungen",
                onAction = onOpenSettings,
            )
            else -> PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (state.boxes.isEmpty()) {
                    ConnectionEmptyState(
                        title = "Keine TB2 gefunden",
                        detail = "TeddyRemote zeigt ausschließlich Boxen mit boxGeneration = 2.",
                        action = "Aktualisieren",
                        onAction = onRefresh,
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(360.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(state.boxes, key = { "${state.profiles.activeProfileId}:${it.box.id}" }) { model ->
                            TonieboxCard(
                                model = model,
                                showTonieId = state.profiles.showTonieId,
                                highlighted = state.focusedBoxId?.equals(model.box.id, ignoreCase = true) == true,
                                onPlayback = { action -> onPlayback(model.box.id, action) },
                                onSeek = { chapter, positionMs -> onSeek(model.box.id, chapter, positionMs) },
                                onResumePlayback = { onResumePlayback(model.box.id) },
                                onDeclineResume = { onDeclineResume(model.box.id) },
                                onRefreshPlaylist = { onRefreshPlaylist(model.box.id) },
                                onVolume = { onVolume(model.box.id, it) },
                                onPing = { onPing(model.box.id) },
                                onBedtime = { enabled, duration -> onBedtime(model.box.id, enabled, duration) },
                                onSleep = { onSleep(model.box.id) },
                                onBrightness = { onBrightness(model.box.id, it) },
                                onBedtimeBrightness = { onBedtimeBrightness(model.box.id, it) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TonieboxCard(
    model: BoxUiModel,
    showTonieId: Boolean,
    highlighted: Boolean,
    onPlayback: (String) -> Unit,
    onSeek: (Int, Long) -> Unit,
    onResumePlayback: () -> Unit,
    onDeclineResume: () -> Unit,
    onRefreshPlaylist: () -> Unit,
    onVolume: (Int) -> Unit,
    onPing: () -> Unit,
    onBedtime: (Boolean, Int?) -> Unit,
    onSleep: () -> Unit,
    onBrightness: (Int) -> Unit,
    onBedtimeBrightness: (Int) -> Unit,
) {
    var playlistExpanded by remember(model.box.id) { mutableStateOf(false) }
    var deviceExpanded by remember(model.box.id) { mutableStateOf(false) }
    var bedtimeDialogVisible by remember(model.box.id) { mutableStateOf(false) }
    var sleepDialogVisible by remember(model.box.id) { mutableStateOf(false) }
    val runtime = model.box.runtime
    var expanded by rememberSaveable(model.box.id, runtime.online) { mutableStateOf(runtime.online) }
    val confirmedVolume = model.desiredVolume ?: runtime.volume.level ?: BoxVolume.MIN_LEVEL
    val currentChapter = runtime.playback.chapter
    val fallbackDurationMs = model.metadata?.playlist
        ?.firstOrNull { it.index == currentChapter }
        ?.durationMs
    val calculatedProgress = rememberChapterProgress(runtime.playback, fallbackDurationMs)
    var draggedSeekMs by remember(model.box.id, runtime.playback.ruid, runtime.playback.contentVersion, currentChapter) {
        mutableStateOf<Long?>(null)
    }
    var pendingSeek by remember(model.box.id, runtime.playback.ruid, runtime.playback.contentVersion, currentChapter) {
        mutableStateOf<PendingSeek?>(null)
    }
    val displayedProgress = calculatedProgress?.let { progress ->
        progress.copy(
            positionMs = (draggedSeekMs ?: pendingSeek?.positionMs ?: progress.positionMs)
                .coerceIn(0L, progress.durationMs),
        )
    }
    LaunchedEffect(runtime.playback.chapterUntilMs, currentChapter, model.commandError) {
        val pending = pendingSeek ?: return@LaunchedEffect
        if (
            model.commandError != null ||
            currentChapter != pending.chapter ||
            runtime.playback.chapterUntilMs != pending.baselineChapterUntilMs
        ) {
            pendingSeek = null
        }
    }
    LaunchedEffect(pendingSeek) {
        val pending = pendingSeek ?: return@LaunchedEffect
        delay(SEEK_CONFIRMATION_TIMEOUT_MS)
        if (pendingSeek == pending) pendingSeek = null
    }
    fun submitSeek(positionMs: Long) {
        val progress = calculatedProgress ?: return
        val chapter = currentChapter ?: return
        val target = positionMs.coerceIn(0L, progress.lastSeekableMs)
        draggedSeekMs = null
        pendingSeek = PendingSeek(chapter, target, runtime.playback.chapterUntilMs)
        onSeek(chapter, target)
    }
    var brightness by remember(model.box.id, model.ringBrightness) {
        mutableFloatStateOf((model.ringBrightness ?: 100).toFloat())
    }
    val remoteControlVisible = isRemoteControlVisible(runtime.online, runtime.lastConnection)
    val bedtimeRemaining = rememberBedtimeRemaining(runtime.bedtime)
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize().clickable(
            onClickLabel = if (expanded) "Box einklappen" else "Box ausklappen",
        ) { expanded = !expanded },
        colors = CardDefaults.cardColors(),
        border = if (highlighted) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlighted) 8.dp else 2.dp),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!expanded) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AsyncImage(model.boxImageUrl, model.displayName, Modifier.size(48.dp), contentScale = ContentScale.Fit)
                    Column(Modifier.weight(1f)) {
                        Text(model.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (runtime.online) "Online" else "Zuletzt ${relativeLastSeen(runtime.lastConnection)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(Icons.Rounded.ExpandMore, "Box ausklappen")
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (model.boxImageUrl == null) 76.dp else 292.dp)
                        .clip(RoundedCornerShape(20.dp)),
                ) {
                    model.boxImageUrl?.let { image ->
                        AsyncImage(
                            model = image,
                            contentDescription = model.box.boxName,
                            modifier = Modifier.fillMaxSize().padding(top = 2.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().align(Alignment.TopStart).padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                model.box.boxName.ifBlank { model.box.commonName.ifBlank { model.box.id } },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                if (runtime.online) "Online" else "Zuletzt ${relativeLastSeen(runtime.lastConnection)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (runtime.online) Color(0xFF16834B) else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            Modifier.size(12.dp).clip(RoundedCornerShape(50)).background(
                                if (runtime.online) Color(0xFF28A862) else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        )
                        if (remoteControlVisible) {
                            IconButton(onClick = { deviceExpanded = !deviceExpanded }) {
                                Icon(Icons.Rounded.MoreVert, "Geräteoptionen")
                            }
                        }
                    }
                }

                if (remoteControlVisible) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = model.metadata?.pictureUrl,
                            contentDescription = model.metadata?.title,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                model.metadata?.title ?: runtime.playback.tonie ?: "Kein Tonie",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                currentTrackTitle(model),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            runtime.playback.ruid?.takeIf { showTonieId }?.let {
                                Text(it.uppercase(), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        VolumeControlButton(
                            volume = confirmedVolume,
                            enabled = runtime.controls.volume && model.pendingCommand == null,
                            onVolume = onVolume,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    runtime.battery.percent?.let {
                        StatusChip(Icons.Rounded.BatteryChargingFull, "$it %")
                    }
                    if ((runtime.headphones.connectedCount ?: 0) > 0) {
                        StatusChip(Icons.Rounded.Headphones, "${runtime.headphones.connectedCount} verbunden")
                    }
                    if (runtime.bedtime.isActive) {
                        StatusChip(
                            Icons.Rounded.Bedtime,
                            bedtimeRemaining?.let { "Bedtime ${formatCountdown(it)}" } ?: "Bedtime aktiv",
                        )
                    }
                }

                if (remoteControlVisible) {
                    if (runtime.controls.bedtime || runtime.controls.sleep || runtime.bedtime.isActive) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { bedtimeDialogVisible = true },
                                enabled = runtime.controls.bedtime && model.pendingCommand == null,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.Bedtime, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (runtime.bedtime.isActive) "Bedtime" else "Bedtime starten")
                            }
                            OutlinedButton(
                                onClick = { sleepDialogVisible = true },
                                enabled = runtime.controls.sleep && model.pendingCommand == null,
                            ) {
                                Icon(Icons.Rounded.PowerSettingsNew, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Schlafen")
                            }
                        }
                    }

                    val playbackEnabled = runtime.controls.playback && model.pendingCommand == null
                    val seekEnabled = playbackEnabled && displayedProgress != null && displayedProgress.durationMs > 1L
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            enabled = playbackEnabled,
                            onClick = { onPlayback("prev") },
                        ) { Icon(Icons.Rounded.SkipPrevious, "Vorheriges Kapitel") }
                        IconButton(
                            enabled = seekEnabled,
                            onClick = {
                                displayedProgress?.let {
                                    submitSeek(PlaybackProgress.shifted(it, -SEEK_STEP_MS))
                                }
                            },
                        ) { Icon(Icons.Rounded.Replay30, "30 Sekunden zurück") }
                        FilledIconButton(
                            enabled = playbackEnabled,
                            onClick = { onPlayback(if (runtime.playback.isPlaying) "pause" else "start") },
                            modifier = Modifier.size(64.dp),
                        ) {
                            if (model.pendingCommand?.startsWith("playback") == true) {
                                CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    if (runtime.playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    "Play/Pause",
                                    Modifier.size(32.dp),
                                )
                            }
                        }
                        IconButton(
                            enabled = seekEnabled,
                            onClick = {
                                displayedProgress?.let {
                                    submitSeek(PlaybackProgress.shifted(it, SEEK_STEP_MS))
                                }
                            },
                        ) { Icon(Icons.Rounded.Forward30, "30 Sekunden vor") }
                        IconButton(
                            enabled = playbackEnabled,
                            onClick = { onPlayback("next") },
                        ) { Icon(Icons.Rounded.SkipNext, "Nächstes Kapitel") }
                    }

                    Slider(
                        value = displayedProgress?.positionMs?.toFloat() ?: 0f,
                        onValueChange = { draggedSeekMs = it.roundToLong() },
                        onValueChangeFinished = {
                            draggedSeekMs?.let(::submitSeek)
                        },
                        enabled = seekEnabled,
                        valueRange = 0f..(displayedProgress?.lastSeekableMs?.toFloat() ?: 1f),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            displayedProgress?.positionMs?.let(PlaybackProgress::formatTime) ?: "--:--",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            displayedProgress?.remainingMs?.let { "−${PlaybackProgress.formatTime(it)}" } ?: "−--:--",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    model.resumeOffer?.let { offer ->
                        ResumePlaybackOffer(
                            offer = offer,
                            enabled = playbackEnabled && !offer.pending,
                            onResume = onResumePlayback,
                            onDecline = onDeclineResume,
                        )
                    }

                    model.commandError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    val playlist = model.metadata?.playlist.orEmpty()
                    val playlistCanLoad = runtime.playback.ruid?.matches(RUID_PATTERN) == true
                    OutlinedButton(
                        onClick = {
                            playlistExpanded = !playlistExpanded
                            if (playlistExpanded && model.metadata?.playlistComplete != true) onRefreshPlaylist()
                        },
                        enabled = playlist.isNotEmpty() || playlistCanLoad,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.QueueMusic, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (playlist.isEmpty()) "Kapitelinformationen laden" else "Playlist (${playlist.size})")
                        Spacer(Modifier.weight(1f))
                        Icon(if (playlistExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null)
                    }
                    AnimatedVisibility(playlistExpanded) {
                        if (playlist.isEmpty()) {
                            Text(
                                if (model.metadata?.metadataState == "pending") {
                                    "Kapitelinformationen werden nachgeladen. Die Anzeige aktualisiert sich automatisch."
                                } else {
                                    "Kapitelanzahl und Laufzeiten sind noch unbekannt. Tippe zum erneuten Laden auf die Schaltfläche."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                        } else {
                            Column {
                                model.metadata?.totalDurationMs?.let { total ->
                                    Text("Gesamt: ${PlaybackProgress.formatTime(total)}", style = MaterialTheme.typography.labelSmall)
                                }
                                playlist.forEach { track ->
                                    val selected = runtime.playback.chapter == track.index
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                                            )
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("${track.index + 1}.", modifier = Modifier.width(28.dp))
                                        Text(track.title, modifier = Modifier.weight(1f), maxLines = 2)
                                        Text(track.durationMs?.let(PlaybackProgress::formatTime) ?: "—", style = MaterialTheme.typography.labelSmall)
                                        IconButton(
                                            enabled = runtime.controls.playback,
                                            onClick = { onSeek(track.index, 0L) },
                                        ) { Icon(Icons.Rounded.PlayArrow, "Kapitel abspielen") }
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(deviceExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HorizontalDivider()
                            Text("Gerät", style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Brightness6, null)
                                Slider(
                                    value = brightness,
                                    onValueChange = { brightness = it },
                                    onValueChangeFinished = { onBrightness(brightness.toInt()) },
                                    valueRange = 0f..100f,
                                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                                )
                                Text("${brightness.toInt()} %")
                            }
                            OutlinedButton(onClick = onPing, enabled = runtime.controls.ping) {
                                Icon(Icons.Rounded.Refresh, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Box anpingen")
                            }
                        }
                    }
                }
            }
        }
    }

    if (bedtimeDialogVisible) {
        BedtimeDialog(
            active = runtime.bedtime.isActive,
            remainingSeconds = bedtimeRemaining,
            initialMinutes = ((runtime.bedtime.defaultDuration ?: runtime.bedtime.duration ?: 1_800) / 60)
                .coerceIn(BEDTIME_MINUTES_MIN, BEDTIME_MINUTES_MAX),
            bedtimeBrightness = model.bedtimeRingBrightness ?: DEFAULT_BEDTIME_BRIGHTNESS,
            onDismiss = { bedtimeDialogVisible = false },
            onStart = { minutes ->
                bedtimeDialogVisible = false
                onBedtime(true, minutes * 60)
            },
            onStop = {
                bedtimeDialogVisible = false
                onBedtime(false, null)
            },
            onBrightness = onBedtimeBrightness,
        )
    }

    if (sleepDialogVisible) {
        SleepDialog(
            bedtimeActive = runtime.bedtime.isActive,
            onDismiss = { sleepDialogVisible = false },
            onConfirm = {
                sleepDialogVisible = false
                onSleep()
            },
        )
    }
}

@Composable
private fun ResumePlaybackOffer(
    offer: ResumeOffer,
    enabled: Boolean,
    onResume: () -> Unit,
    onDecline: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Restore, null)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Bei Kapitel ${offer.chapter + 1} fortsetzen?", style = MaterialTheme.typography.titleSmall)
                    Text(
                        offer.chapterTitle,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Kapitel startet am Anfang. Zuletzt gehört: ${PlaybackProgress.formatTime(offer.positionMs)}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (offer.contentTitle.isNotBlank()) {
                        Text(
                            offer.contentTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            offer.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDecline, enabled = enabled) { Text("Nein") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onResume, enabled = enabled) {
                    if (offer.pending) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Zum Kapitelanfang")
                    }
                }
            }
        }
    }
}

@Composable
private fun BedtimeDialog(
    active: Boolean,
    remainingSeconds: Long?,
    initialMinutes: Int,
    bedtimeBrightness: Int,
    onDismiss: () -> Unit,
    onStart: (Int) -> Unit,
    onStop: () -> Unit,
    onBrightness: (Int) -> Unit,
) {
    var minutes by remember(initialMinutes) { mutableFloatStateOf(initialMinutes.toFloat()) }
    var brightness by remember(bedtimeBrightness) { mutableFloatStateOf(bedtimeBrightness.toFloat()) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(20.dp).heightIn(max = 760.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                DialogHeader(
                    icon = Icons.Rounded.Bedtime,
                    eyebrow = if (active) "BEDTIME AKTIV" else "GUTE NACHT",
                    title = if (active) "Bedtime anpassen" else "Bedtime starten",
                    onDismiss = onDismiss,
                )

                if (active) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("NOCH", style = MaterialTheme.typography.labelMedium)
                            Text(
                                remainingSeconds?.let(::formatCountdown) ?: "Aktiv",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("Dauer", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.weight(1f))
                            Text(
                                formatBedtimeMinutes(minutes.roundToInt()),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = minutes,
                            onValueChange = {
                                minutes = ((it / BEDTIME_MINUTES_STEP).roundToInt() * BEDTIME_MINUTES_STEP)
                                    .coerceIn(BEDTIME_MINUTES_MIN, BEDTIME_MINUTES_MAX)
                                    .toFloat()
                            },
                            valueRange = BEDTIME_MINUTES_MIN.toFloat()..BEDTIME_MINUTES_MAX.toFloat(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BEDTIME_PRESETS.forEach { preset ->
                                FilterChip(
                                    selected = minutes.roundToInt() == preset,
                                    onClick = { minutes = preset.toFloat() },
                                    label = { Text(formatBedtimeMinutes(preset)) },
                                )
                            }
                        }
                    }
                }

                if (active) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(42.dp).clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Brightness6, null, Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Ringhelligkeit", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${brightness.roundToInt()} % im Bedtime-Modus",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Slider(
                                value = brightness,
                                onValueChange = { brightness = it },
                                onValueChangeFinished = { onBrightness(brightness.roundToInt()) },
                                valueRange = 0f..100f,
                            )
                        }
                    }
                }

                Button(
                    onClick = { onStart(minutes.roundToInt()) },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Icon(Icons.Rounded.Bedtime, null)
                    Spacer(Modifier.width(10.dp))
                    Text(if (active) "Mit neuer Dauer starten" else "Bedtime starten")
                }
                if (active) {
                    OutlinedButton(
                        onClick = onStop,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text("Bedtime beenden")
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepDialog(
    bedtimeActive: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                DialogHeader(
                    icon = Icons.Rounded.PowerSettingsNew,
                    eyebrow = "SCHLAFZUSTAND",
                    title = "Box schlafen legen?",
                    onDismiss = onDismiss,
                )
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            if (bedtimeActive) {
                                "Bedtime ist bereits aktiv. Der Schlafbefehl kann direkt gesendet werden."
                            } else {
                                "TeddyRemote aktiviert zuerst fünf Minuten Bedtime und wartet auf die Bestätigung der Box. Danach folgt automatisch der Schlafbefehl."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            "Der Ton wird kurz ausgeblendet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, null)
                    Spacer(Modifier.width(10.dp))
                    Text("Jetzt schlafen legen")
                }
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Abbrechen")
                }
            }
        }
    }
}

@Composable
private fun DialogHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    eyebrow: String,
    title: String,
    onDismiss: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(58.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, Modifier.size(30.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(eyebrow, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        }
        IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Schließen") }
    }
}

@Composable
private fun rememberBedtimeRemaining(bedtime: BedtimeRuntime): Long? {
    val remaining by produceState<Long?>(
        initialValue = bedtime.remainingSeconds(),
        bedtime.state,
        bedtime.duration,
        bedtime.until,
        bedtime.updatedAt,
    ) {
        while (bedtime.isActive) {
            value = bedtime.remainingSeconds()
            if (value == 0L) break
            delay(1_000)
        }
    }
    return remaining
}

@Composable
private fun rememberChapterProgress(
    playback: PlaybackRuntime,
    fallbackDurationMs: Long?,
): ChapterProgress? {
    val progress by produceState<ChapterProgress?>(
        initialValue = PlaybackProgress.calculate(playback, fallbackDurationMs, System.currentTimeMillis()),
        playback.status,
        playback.updatedAt,
        playback.chapterUntilMs,
        playback.chapterDuration,
        fallbackDurationMs,
    ) {
        while (true) {
            value = PlaybackProgress.calculate(playback, fallbackDurationMs, System.currentTimeMillis())
            if (!playback.isPlaying || value?.remainingMs == 0L) break
            delay(PLAYBACK_PROGRESS_TICK_MS)
        }
    }
    return progress
}

@Composable
private fun VolumeControlButton(
    volume: Int,
    enabled: Boolean,
    onVolume: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var submittedVolume by remember { mutableStateOf<Int?>(null) }
    var displayedVolume by remember { mutableFloatStateOf(volume.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    LaunchedEffect(volume, submittedVolume, isDragging) {
        if (isDragging) return@LaunchedEffect
        val submitted = submittedVolume
        if (submitted == null || submitted == volume) {
            displayedVolume = volume.toFloat()
            submittedVolume = null
        }
    }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            enabled = enabled,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, "Lautstärke $volume")
            Spacer(Modifier.width(4.dp))
            Text(volume.toString(), style = MaterialTheme.typography.labelLarge)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(displayedVolume.roundToInt().toString(), style = MaterialTheme.typography.titleMedium)
                Box(
                    modifier = Modifier.width(VOLUME_SLIDER_CROSS_AXIS).height(VOLUME_SLIDER_CONTAINER_HEIGHT),
                    contentAlignment = Alignment.Center,
                ) {
                    Slider(
                        value = displayedVolume,
                        onValueChange = {
                            isDragging = true
                            displayedVolume = it
                        },
                        onValueChangeFinished = {
                            isDragging = false
                            val requestedVolume = BoxVolume.clamp(displayedVolume.roundToInt())
                            displayedVolume = requestedVolume.toFloat()
                            submittedVolume = requestedVolume
                            onVolume(requestedVolume)
                        },
                        enabled = enabled,
                        valueRange = BoxVolume.MIN_LEVEL.toFloat()..BoxVolume.MAX_LEVEL.toFloat(),
                        steps = BoxVolume.SLIDER_STEPS,
                        modifier = Modifier.requiredWidth(VOLUME_SLIDER_LENGTH).rotate(-90f),
                    )
                }
                Text("Lautstärke", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private val VOLUME_SLIDER_LENGTH = 280.dp
private val VOLUME_SLIDER_CONTAINER_HEIGHT = 300.dp
private val VOLUME_SLIDER_CROSS_AXIS = 72.dp

@Composable
private fun StatusChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    AssistChip(onClick = {}, label = { Text(label) }, leadingIcon = { Icon(icon, null, Modifier.size(18.dp)) })
}

@Composable
fun ConnectionBadge(status: LinkStatus, label: String) {
    val color = when (status) {
        LinkStatus.CONNECTED -> Color(0xFF28A862)
        LinkStatus.WARNING, LinkStatus.CONNECTING -> Color(0xFFF0A020)
        LinkStatus.ERROR -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outline
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ConnectionEmptyState(title: String, detail: String, action: String, onAction: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onAction) { Text(action) }
        }
    }
}

private data class PendingSeek(
    val chapter: Int,
    val positionMs: Long,
    val baselineChapterUntilMs: Long?,
)

private val RUID_PATTERN = Regex("^[0-9A-Fa-f]{16}$")

private fun relativeLastSeen(epochSeconds: Long): String {
    if (epochSeconds <= 0) return "unbekannt"
    val seconds = (System.currentTimeMillis() / 1_000 - epochSeconds).coerceAtLeast(0)
    return when {
        seconds < 60 -> "vor ${seconds}s"
        seconds < 3_600 -> "vor ${seconds / 60} min"
        seconds < 86_400 -> "vor ${seconds / 3_600} h"
        else -> DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochSecond(epochSeconds))
    }
}


private fun formatCountdown(seconds: Long): String {
    val hours = seconds / 3_600
    val minutes = (seconds % 3_600) / 60
    val remainder = seconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, remainder)
    else "%d:%02d".format(minutes, remainder)
}

private fun formatBedtimeMinutes(minutes: Int): String {
    if (minutes < 60) return "$minutes min"
    val hours = minutes / 60
    val remainder = minutes % 60
    return if (remainder == 0) "$hours h" else "$hours h $remainder min"
}

private fun isRemoteControlVisible(online: Boolean, lastConnection: Long): Boolean {
    if (online) return true
    if (lastConnection <= 0L) return false
    val offlineSeconds = (System.currentTimeMillis() / 1_000 - lastConnection).coerceAtLeast(0L)
    return offlineSeconds <= REMOTE_CONTROL_GRACE_SECONDS
}

private const val REMOTE_CONTROL_GRACE_SECONDS = 3 * 60L
private const val PLAYBACK_PROGRESS_TICK_MS = 1_000L
private const val SEEK_STEP_MS = 30_000L
private const val SEEK_CONFIRMATION_TIMEOUT_MS = 3_000L
private const val BEDTIME_MINUTES_MIN = 5
private const val BEDTIME_MINUTES_MAX = 24 * 60
private const val BEDTIME_MINUTES_STEP = 5
private const val DEFAULT_BEDTIME_BRIGHTNESS = 75
private val BEDTIME_PRESETS = listOf(5, 15, 30, 60, 120)
