package ru.flaf1x.bplog.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import ru.flaf1x.bplog.ui.BPViewModel
import ru.flaf1x.bplog.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.RadioButton

enum class ReminderType { NONE, MORNING, DAY, EVENING }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: BPViewModel,
    onNavigateBack: () -> Unit
) {
    val confirmDelete by viewModel.confirmDelete.collectAsState()
    val useSimpleLabels by viewModel.useSimpleLabels.collectAsState()
    
    val morningReminder by viewModel.morningReminder.collectAsState()
    val dayReminder by viewModel.dayReminder.collectAsState()
    val eveningReminder by viewModel.eveningReminder.collectAsState()

    var activeReminderType by remember { mutableStateOf(ReminderType.NONE) }
    var pendingEnableType by remember { mutableStateOf(ReminderType.NONE) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Language handling
    val currentLocale = AppCompatDelegate.getApplicationLocales().toLanguageTags()
    val currentLanguage = when {
        currentLocale.contains("ru") -> stringResource(R.string.language_russian)
        currentLocale.contains("en") -> stringResource(R.string.language_english)
        else -> stringResource(R.string.language_system)
    }

    if (showLanguageDialog) {
        val languages = listOf(
            stringResource(R.string.language_system) to "",
            stringResource(R.string.language_english) to "en",
            stringResource(R.string.language_russian) to "ru"
        )
        
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.language)) },
            text = {
                Column(Modifier.selectableGroup()) {
                    languages.forEach { (name, tag) ->
                        val selected = if (tag.isEmpty()) {
                            currentLocale.isEmpty()
                        } else {
                            currentLocale.contains(tag)
                        }
                        
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .selectable(
                                    selected = selected,
                                    onClick = {
                                        val appLocale = if (tag.isEmpty()) {
                                            LocaleListCompat.getEmptyLocaleList()
                                        } else {
                                            LocaleListCompat.forLanguageTags(tag)
                                        }
                                        AppCompatDelegate.setApplicationLocales(appLocale)
                                        showLanguageDialog = false
                                    },
                                    role = Role.RadioButton
                                )
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = null // null recommended for accessibility with selectable
                            )
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(start = 16.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    fun checkPermissionAndEnable(type: ReminderType) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                when (type) {
                    ReminderType.MORNING -> viewModel.setMorningReminder(true, morningReminder.second, morningReminder.third)
                    ReminderType.DAY -> viewModel.setDayReminder(true, dayReminder.second, dayReminder.third)
                    ReminderType.EVENING -> viewModel.setEveningReminder(true, eveningReminder.second, eveningReminder.third)
                    else -> {}
                }
            } else {
                pendingEnableType = type
            }
        } else {
            when (type) {
                ReminderType.MORNING -> viewModel.setMorningReminder(true, morningReminder.second, morningReminder.third)
                ReminderType.DAY -> viewModel.setDayReminder(true, dayReminder.second, dayReminder.third)
                ReminderType.EVENING -> viewModel.setEveningReminder(true, eveningReminder.second, eveningReminder.third)
                else -> {}
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted && pendingEnableType != ReminderType.NONE) {
                checkPermissionAndEnable(pendingEnableType)
                pendingEnableType = ReminderType.NONE
            }
        }
    )

    if (pendingEnableType != ReminderType.NONE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        androidx.compose.runtime.LaunchedEffect(pendingEnableType) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (activeReminderType != ReminderType.NONE) {
        val (initialHour, initialMinute) = when (activeReminderType) {
            ReminderType.MORNING -> morningReminder.second to morningReminder.third
            ReminderType.DAY -> dayReminder.second to dayReminder.third
            ReminderType.EVENING -> eveningReminder.second to eveningReminder.third
            else -> 9 to 0
        }

        val timePickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = true
        )
        var showTimeInput by remember { mutableStateOf(false) }

        TimePickerDialog(
            onDismissRequest = { activeReminderType = ReminderType.NONE },
            confirmButton = {
                TextButton(onClick = {
                    when (activeReminderType) {
                        ReminderType.MORNING -> viewModel.setMorningReminder(morningReminder.first, timePickerState.hour, timePickerState.minute)
                        ReminderType.DAY -> viewModel.setDayReminder(dayReminder.first, timePickerState.hour, timePickerState.minute)
                        ReminderType.EVENING -> viewModel.setEveningReminder(eveningReminder.first, timePickerState.hour, timePickerState.minute)
                        else -> {}
                    }
                    activeReminderType = ReminderType.NONE
                }) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { activeReminderType = ReminderType.NONE }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            toggleButton = {
                IconButton(onClick = { showTimeInput = !showTimeInput }) {
                    Icon(
                        if (showTimeInput) Icons.Default.Schedule else Icons.Default.Keyboard,
                        contentDescription = if (showTimeInput) stringResource(R.string.switch_to_clock) else stringResource(R.string.switch_to_keyboard)
                    )
                }
            }
        ) {
            if (showTimeInput) {
                TimeInput(state = timePickerState)
            } else {
                TimePicker(state = timePickerState)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            SettingsGroup(stringResource(R.string.general)) {
                SettingsActionItem(
                    title = stringResource(R.string.language),
                    subtitle = currentLanguage,
                    icon = Icons.Default.Language,
                    onClick = { showLanguageDialog = true }
                )
                SettingsSwitchItem(
                    title = stringResource(R.string.confirm_delete),
                    subtitle = stringResource(R.string.confirm_delete_subtitle),
                    checked = confirmDelete,
                    onCheckedChange = { viewModel.setConfirmDelete(it) }
                )
                SettingsSwitchItem(
                    title = stringResource(R.string.simple_labels),
                    subtitle = stringResource(R.string.simple_labels_subtitle),
                    checked = useSimpleLabels,
                    onCheckedChange = { viewModel.setUseSimpleLabels(it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SettingsGroup(stringResource(R.string.notifications)) {
                ReminderItem(
                    title = stringResource(R.string.morning),
                    enabled = morningReminder.first,
                    hour = morningReminder.second,
                    minute = morningReminder.third,
                    onCheckedChange = { enabled ->
                        if (enabled) checkPermissionAndEnable(ReminderType.MORNING)
                        else viewModel.setMorningReminder(false, morningReminder.second, morningReminder.third)
                    },
                    onClick = { activeReminderType = ReminderType.MORNING }
                )
                ReminderItem(
                    title = stringResource(R.string.day),
                    enabled = dayReminder.first,
                    hour = dayReminder.second,
                    minute = dayReminder.third,
                    onCheckedChange = { enabled ->
                        if (enabled) checkPermissionAndEnable(ReminderType.DAY)
                        else viewModel.setDayReminder(false, dayReminder.second, dayReminder.third)
                    },
                    onClick = { activeReminderType = ReminderType.DAY }
                )
                ReminderItem(
                    title = stringResource(R.string.evening),
                    enabled = eveningReminder.first,
                    hour = eveningReminder.second,
                    minute = eveningReminder.third,
                    onCheckedChange = { enabled ->
                        if (enabled) checkPermissionAndEnable(ReminderType.EVENING)
                        else viewModel.setEveningReminder(false, eveningReminder.second, eveningReminder.third)
                    },
                    onClick = { activeReminderType = ReminderType.EVENING }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SettingsGroup(stringResource(R.string.data)) {
                val allEntries by viewModel.allEntries.collectAsState()
                val sendReportTitle = stringResource(R.string.send_report)
                SettingsActionItem(
                    title = stringResource(R.string.export_pdf),
                    subtitle = stringResource(R.string.export_pdf_subtitle),
                    icon = Icons.Default.Description,
                    onClick = {
                        val helper = ru.flaf1x.bplog.util.ExportHelper(context)
                        val file = helper.exportToPdf(allEntries)
                        if (file != null) {
                            val uri = androidx.core.content.FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.provider",
                                file
                            )
                            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(android.content.Intent.createChooser(intent, sendReportTitle))
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                content()
            }
        }
    }
}

@Composable
fun SettingsSwitchItem(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun ReminderItem(
    title: String,
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (enabled) onClick() else onCheckedChange(true) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            if (enabled) {
                val time = LocalTime.of(hour, minute)
                Text(
                    text = time.format(DateTimeFormatter.ofPattern("HH:mm")),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = stringResource(R.string.disabled),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingsActionItem(
    title: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 16.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    toggleButton: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                content()
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    toggleButton()
                    Spacer(modifier = Modifier.weight(1f))
                    dismissButton()
                    Spacer(modifier = Modifier.width(8.dp))
                    confirmButton()
                }
            }
        }
    }
}
