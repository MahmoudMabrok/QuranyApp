package education.mahmoud.quranyapp.feature.listen.compose

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.feature.home_Activity.compose.SafeInsets
import education.mahmoud.quranyapp.feature.home_Activity.compose.paddingExceptBottom
import education.mahmoud.quranyapp.feature.gotoscreen.GoToInput
import education.mahmoud.quranyapp.datalayer.local.room.SuraItem
import education.mahmoud.quranyapp.feature.listen.ListenInput
import education.mahmoud.quranyapp.feature.listen.ListenMode
import education.mahmoud.quranyapp.feature.listen.ListenPhase
import education.mahmoud.quranyapp.feature.listen.ListenViewModel
import education.mahmoud.quranyapp.feature.listen.Reciter
import education.mahmoud.quranyapp.feature.listen.ReciterDownloads
import education.mahmoud.quranyapp.feature.listen.SessionMode
import androidx.compose.ui.platform.testTag
import education.mahmoud.quranyapp.feature.setting.compose.SettingsCard
private const val SURA_WEIGHT = 1.6f

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListenScreen(viewModel: ListenViewModel, onBack: () -> Unit) {
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val message = viewModel.message
    val scrollState = rememberScrollState()
    val downloading = viewModel.phase is ListenPhase.Downloading
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { viewModel.start() }
    val onPlay: () -> Unit = {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.start()
        }
    }
    LaunchedEffect(downloading) {
        if (downloading) scrollState.animateScrollTo(0)
    }
    LaunchedEffect(message) {
        if (message != null) {
            viewModel.consumeMessage()
            snackbar.showSnackbar(context.getString(message))
        }
    }

    ListenUiTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            if (viewModel.showMemorizationGuide) {
                ListenMemorizationGuideDialog(
                    onDismiss = { viewModel.dismissMemorizationGuide(markSeen = true) },
                )
            }

            Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = SafeInsets.content,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                windowInsets = SafeInsets.topBar,
                title = { Text(stringResource(R.string.listen)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        val mirror = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            modifier = Modifier.scale(scaleX = mirror, scaleY = 1f),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .paddingExceptBottom(padding)
                .verticalScroll(scrollState)
                // bottom inset inside the scroll: content scrolls behind the nav bar but ends above it
                .padding(bottom = padding.calculateBottomPadding())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            when (val phase = viewModel.phase) {
                is ListenPhase.Playing -> ListenPlayerCard(
                    phase = phase,
                    onPrevious = viewModel::previous,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onNext = viewModel::next,
                    onStop = viewModel::stop,
                )
                else -> {
                    if (phase is ListenPhase.Downloading) {
                        Spacer(Modifier.height(12.dp))
                        DownloadCard(phase, onCancel = viewModel::stop)
                    }
                    ListenSelectionForm(
                        suras = viewModel.suras,
                        form = viewModel.form,
                        errors = viewModel.validation().second,
                        ayahCount = viewModel::ayahCount,
                        onFormChange = viewModel::updateForm,
                        onReciterClicked = viewModel::onReciterClicked,
                        onOpenMemorizationGuide = viewModel::openMemorizationGuide,
                        enabled = phase !is ListenPhase.Downloading,
                    )
                    Spacer(Modifier.height(20.dp))
                    if (phase !is ListenPhase.Downloading) {
                        Button(
                            onClick = onPlay,
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("listen_play_button"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Text(stringResource(R.string.listen_play), modifier = Modifier.padding(start = 8.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        ListenSessionLogSection(
                            sessions = viewModel.sessionLog,
                            suraName = viewModel::suraName,
                            enabled = true,
                            onUse = viewModel::applySession,
                            onDelete = viewModel::removeSession,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    DownloadsSection(viewModel.downloads, enabled = phase !is ListenPhase.Downloading, onDelete = viewModel::deleteDownloads)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun ListenSelectionForm(
    suras: List<SuraItem>,
    form: ListenInput.Form,
    errors: ListenInput.Errors,
    ayahCount: (Int) -> Int,
    onFormChange: (ListenInput.Form) -> Unit,
    onReciterClicked: (Reciter) -> Unit,
    onOpenMemorizationGuide: () -> Unit,
    enabled: Boolean,
) {
    val startMax = ayahCount(form.startSura)
    val endMax = ayahCount(form.endSura)

    ListenSectionHeader(
        R.string.listen_mode,
        onHelp = if (form.listenMode == ListenMode.MEMORIZATION) onOpenMemorizationGuide else null,
    )
    SettingsCard {
        Column(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp).testTag("listen_mode_card"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ListenMode.values().forEach { mode ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = enabled) {
                            if (enabled) onFormChange(form.copy(listenMode = mode))
                        }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                ) {
                    RadioButton(
                        selected = form.listenMode == mode,
                        onClick = { if (enabled) onFormChange(form.copy(listenMode = mode)) },
                        enabled = enabled,
                    )
                    Column(Modifier.padding(start = 4.dp, top = 12.dp)) {
                        Text(
                            stringResource(
                                when (mode) {
                                    ListenMode.STANDARD -> R.string.listen_mode_standard
                                    ListenMode.MEMORIZATION -> R.string.listen_mode_memorization
                                },
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        if (mode == ListenMode.MEMORIZATION) {
                            Text(
                                stringResource(R.string.listen_mode_memorization_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    ListenSectionHeader(R.string.listen_reciter)
    SettingsCard {
        Column(
            Modifier
                .padding(16.dp)
                .then(
                    if (form.listenMode == ListenMode.MEMORIZATION) {
                        Modifier.testTag("listen_mem_reciter_single")
                    } else {
                        Modifier
                    },
                ),
        ) {
            val reciterTitle = if (form.listenMode == ListenMode.MEMORIZATION) {
                R.string.listen_pick_one_reciter
            } else {
                R.string.listen_pick_reciters
            }
            Text(stringResource(reciterTitle), style = MaterialTheme.typography.titleMedium)
            if (form.listenMode == ListenMode.MEMORIZATION) {
                Text(
                    stringResource(R.string.listen_mem_one_reciter_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                    fontFamily = FontFamily.Default,
                )
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Reciter.values().forEach { reciter ->
                    val selected = form.selectedReciters.contains(reciter)
                    FilterChip(
                        selected = selected,
                        onClick = { if (enabled) onReciterClicked(reciter) },
                        label = { Text(stringResource(reciter.nameRes)) },
                        enabled = enabled,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
            }
            if (errors.noReciters) {
                Text(
                    stringResource(R.string.listen_min_reciter),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }

    if (form.listenMode == ListenMode.STANDARD) {
        ListenSectionHeader(R.string.listen_session_mode)
        SettingsCard {
            Column(Modifier.padding(16.dp)) {
                SessionMode.values().forEach { mode ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = form.sessionMode == mode,
                            onClick = { if (enabled) onFormChange(form.copy(sessionMode = mode)) },
                            enabled = enabled,
                        )
                        Text(
                            stringResource(
                                when (mode) {
                                    SessionMode.CHUNK -> R.string.listen_session_chunk
                                    SessionMode.FULL -> R.string.listen_session_full
                                    SessionMode.PER_AYAH -> R.string.listen_session_per_ayah
                                },
                            ),
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
                if (form.sessionMode == SessionMode.CHUNK) {
                    Spacer(Modifier.height(8.dp))
                    NumberInput(
                        value = form.chunkSize,
                        onValue = { onFormChange(form.copy(chunkSize = it)) },
                        label = stringResource(R.string.listen_chunk_size),
                        rangeHint = "10 - 50",
                        isError = errors.chunkSize,
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    ListenSectionHeader(R.string.listen_from)
    SettingsCard {
        SuraAyahRow(
            suras = suras,
            sura = form.startSura,
            onSura = { onFormChange(form.copy(startSura = it, startAyah = "")) },
            ayah = form.startAyah,
            onAyah = { onFormChange(form.copy(startAyah = it)) },
            ayahLabel = stringResource(R.string.listen_start_ayah),
            hint = stringResource(R.string.goto_range, 1, startMax),
            error = errors.startAyah,
            enabled = enabled,
        )
    }

    ListenSectionHeader(R.string.listen_to)
    SettingsCard {
        SuraAyahRow(
            suras = suras,
            sura = form.endSura,
            onSura = { onFormChange(form.copy(endSura = it, endAyah = "")) },
            ayah = form.endAyah,
            onAyah = { onFormChange(form.copy(endAyah = it)) },
            ayahLabel = stringResource(R.string.listen_end_ayah),
            hint = stringResource(R.string.goto_range, 1, endMax),
            error = errors.endAyah,
            enabled = enabled,
        )
    }
    Text(
        stringResource(R.string.listen_empty_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 8.dp, top = 8.dp),
    )
    if (errors.order) {
        Text(
            stringResource(R.string.listen_order_error),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 8.dp, top = 8.dp),
        )
    }

    if (form.listenMode == ListenMode.STANDARD) {
        ListenSectionHeader(R.string.listen_repeat)
        SettingsCard {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberInput(
                    value = form.repeatEach,
                    onValue = { onFormChange(form.copy(repeatEach = it)) },
                    label = stringResource(R.string.listen_repeat_each),
                    rangeHint = stringResource(R.string.goto_range, 1, ListenInput.MAX_REPEAT),
                    isError = errors.repeatEach,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                )
                NumberInput(
                    value = form.repeatAll,
                    onValue = { onFormChange(form.copy(repeatAll = it)) },
                    label = stringResource(R.string.listen_repeat_all),
                    rangeHint = stringResource(R.string.goto_range, 1, ListenInput.MAX_REPEAT),
                    isError = errors.repeatAll,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    } else {
        ListenSectionHeader(R.string.listen_repeat, onHelp = onOpenMemorizationGuide)
        Text(
            stringResource(R.string.listen_mem_repeat_section_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            fontFamily = FontFamily.Default,
        )
        SettingsCard {
            Column(
                Modifier.padding(16.dp).testTag("listen_memorization_repeats"),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val rangeHint = stringResource(R.string.goto_range, 1, ListenInput.MAX_REPEAT)
                NumberInput(
                    value = form.memAyahRepeat,
                    onValue = { onFormChange(form.copy(memAyahRepeat = it)) },
                    label = stringResource(R.string.listen_mem_ayah_repeat),
                    fieldDescription = stringResource(R.string.listen_mem_ayah_repeat_hint),
                    rangeHint = rangeHint,
                    isError = errors.memAyahRepeat,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
                NumberInput(
                    value = form.memGroupRepeat,
                    onValue = { onFormChange(form.copy(memGroupRepeat = it)) },
                    label = stringResource(R.string.listen_mem_group_repeat),
                    fieldDescription = stringResource(R.string.listen_mem_group_repeat_hint),
                    rangeHint = rangeHint,
                    isError = errors.memGroupRepeat,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
                NumberInput(
                    value = form.memRangeRepeat,
                    onValue = { onFormChange(form.copy(memRangeRepeat = it)) },
                    label = stringResource(R.string.listen_mem_range_repeat),
                    fieldDescription = stringResource(R.string.listen_mem_range_repeat_hint),
                    rangeHint = rangeHint,
                    isError = errors.memRangeRepeat,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuraAyahRow(
    suras: List<SuraItem>,
    sura: Int,
    onSura: (Int) -> Unit,
    ayah: String,
    onAyah: (String) -> Unit,
    ayahLabel: String,
    hint: String,
    error: Boolean,
    enabled: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (enabled) expanded = it },
            modifier = Modifier.weight(SURA_WEIGHT),
        ) {
            OutlinedTextField(
                value = suras.firstOrNull { it.index == sura }?.name.orEmpty(),
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text(stringResource(R.string.listen_sura)) },
                supportingText = { Text(" ") },
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                suras.forEach { item ->
                    DropdownMenuItem(
                        text = { Text("${item.index}   ${item.name}") },
                        onClick = {
                            onSura(item.index)
                            expanded = false
                        },
                    )
                }
            }
        }
        NumberInput(
            value = ayah,
            onValue = onAyah,
            label = ayahLabel,
            rangeHint = hint,
            isError = error,
            enabled = enabled,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun NumberInput(
    value: String,
    onValue: (String) -> Unit,
    label: String,
    rangeHint: String,
    isError: Boolean,
    enabled: Boolean,
    modifier: Modifier,
    fieldDescription: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValue(GoToInput.sanitize(it)) },
        label = { Text(label, fontFamily = FontFamily.Default) },
        supportingText = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (!fieldDescription.isNullOrBlank()) {
                    Text(
                        fieldDescription,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Default,
                    )
                }
                Text(rangeHint, fontFamily = FontFamily.Default)
            }
        },
        isError = isError,
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

@Composable
internal fun DownloadsSection(
    downloads: List<ReciterDownloads>,
    enabled: Boolean,
    onDelete: (Reciter?) -> Unit,
) {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<Pair<Boolean, Reciter?>?>(null) }
    fun size(bytes: Long) = android.text.format.Formatter.formatShortFileSize(context, bytes)

    ListenSectionHeader(R.string.downloads_title)
    SettingsCard {
        Column(Modifier.padding(vertical = 8.dp)) {
            if (downloads.isEmpty()) {
                Text(
                    stringResource(R.string.downloads_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            downloads.forEachIndexed { index, item ->
                if (index > 0) Divider(Modifier.padding(horizontal = 16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(item.reciter.nameRes), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.downloads_summary, item.files, size(item.bytes)),
                            style = numberStyle(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { pending = false to item.reciter }, enabled = enabled) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.downloads_delete),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
            if (downloads.isNotEmpty()) {
                Divider(Modifier.padding(horizontal = 16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 4.dp),
                ) {
                    Text(
                        stringResource(R.string.downloads_total, size(downloads.sumOf { it.bytes })),
                        style = numberStyle(),
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { pending = true to null }, enabled = enabled) {
                        Text(stringResource(R.string.downloads_delete_all), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    pending?.let { (all, reciter) ->
        AlertDialog(
            onDismissRequest = { pending = null },
            text = {
                Text(
                    if (all || reciter == null) {
                        stringResource(R.string.downloads_delete_all_confirm)
                    } else {
                        stringResource(R.string.downloads_delete_confirm, stringResource(reciter.nameRes))
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pending = null
                    onDelete(if (all) null else reciter)
                }) { Text(stringResource(R.string.downloads_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text(stringResource(R.string.cancel_action)) }
            },
        )
    }
}

@Composable
private fun DownloadCard(phase: ListenPhase.Downloading, onCancel: () -> Unit) {
    SettingsCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.listen_downloading, phase.done, phase.total),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Default,
            )
            val fraction = if (phase.total == 0) 0f else phase.done / phase.total.toFloat()
            LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
            OutlinedButton(onClick = onCancel, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.cancel_action))
            }
        }
    }
}

@Composable
private fun numberStyle() = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Default)
