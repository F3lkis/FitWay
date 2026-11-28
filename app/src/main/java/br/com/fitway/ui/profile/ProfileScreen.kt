package br.com.fitway.ui.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import br.com.fitway.R
import br.com.fitway.domain.model.GoogleAccount
import br.com.fitway.reminders.canPostNotifications
import br.com.fitway.ui.common.formatTimeOfDay
import br.com.fitway.ui.components.BottomBarSpacer
import br.com.fitway.ui.components.FitWayButton
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import kotlinx.coroutines.flow.Flow

@Composable
fun ProfileRoute(
    state: ProfileUiState,
    errorMessages: Flow<Int>,
    onSignIn: (Context) -> Unit,
    onSignOut: (Context) -> Unit,
    onReminderChange: (enabled: Boolean, minutesOfDay: Int) -> Unit,
) {
    val context = LocalContext.current
    var notificationsAllowed by remember { mutableStateOf(context.canPostNotifications()) }
    LifecycleResumeEffect(Unit) {
        notificationsAllowed = context.canPostNotifications()
        onPauseOrDispose { }
    }
    val openNotificationSettings = {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationsAllowed = context.canPostNotifications()
    }
    val allowLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsAllowed = context.canPostNotifications()
        if (!granted || !notificationsAllowed) openNotificationSettings()
    }
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(errorMessages) {
        errorMessages.collect { snackbarHostState.showSnackbar(context.getString(it)) }
    }
    ProfileScreen(
        state = state,
        notificationsAllowed = notificationsAllowed,
        snackbarHostState = snackbarHostState,
        onSignIn = { onSignIn(context) },
        onSignOut = { onSignOut(context) },
        onRemindersToggle = { enabled ->
            if (enabled && !notificationsAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            onReminderChange(enabled, state.reminderMinutes)
        },
        onReminderTimeChange = { minutes -> onReminderChange(state.remindersEnabled, minutes) },
        onAllowNotifications = {
            val needsRuntimePermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            if (needsRuntimePermission) allowLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) else openNotificationSettings()
        },
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    notificationsAllowed: Boolean,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onRemindersToggle: (Boolean) -> Unit,
    onReminderTimeChange: (Int) -> Unit,
    onAllowNotifications: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    SystemBarsAppearance(lightBackground = true)
    Box(
        modifier
            .fillMaxSize()
            .background(FitWayColors.Background),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(statusBarsAtLeast(40.dp))
                .padding(horizontal = 20.dp),
        ) {
            Text(stringResource(R.string.profile_title), style = FitWayType.SectionTall, color = FitWayColors.Ink)
            Spacer(Modifier.height(21.dp))
            AccountCard(state.account, state.name, state.signingIn, onSignIn, onSignOut)
            Spacer(Modifier.height(16.dp))
            ReminderCard(
                enabled = state.remindersEnabled,
                minutesOfDay = state.reminderMinutes,
                notificationsAllowed = notificationsAllowed,
                onToggle = onRemindersToggle,
                onTimeChange = onReminderTimeChange,
                onAllowNotifications = onAllowNotifications,
            )
            BottomBarSpacer()
        }
        SnackbarHost(
            snackbarHostState,
            Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 20.dp, end = 20.dp, bottom = 100.dp),
        )
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(FitWayColors.White, RoundedCornerShape(23.dp))
            .padding(20.dp),
    ) { content() }
}

@Composable
private fun AccountCard(account: GoogleAccount?, name: String, signingIn: Boolean, onSignIn: () -> Unit, onSignOut: () -> Unit) {
    Card {
        if (account == null && name.isBlank()) {
            Text(stringResource(R.string.profile_signin_title), style = FitWayType.CardTitle, color = FitWayColors.Ink)
            Text(
                text = stringResource(R.string.profile_signin_message),
                style = FitWayType.PlanSubtitle,
                color = FitWayColors.Ink.copy(alpha = 0.5f),
            )
            Spacer(Modifier.height(16.dp))
            GoogleSignInButton(signingIn, onSignIn)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(56.dp)
                        .background(FitWayColors.Lime, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(initials(account?.name ?: name), style = FitWayType.CardTitle, color = FitWayColors.Ink)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = account?.name ?: name,
                        style = FitWayType.CardTitle,
                        color = FitWayColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = account?.email ?: stringResource(R.string.profile_local_account),
                        style = FitWayType.PlanSubtitle,
                        color = FitWayColors.Ink.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (account == null) {
                Spacer(Modifier.height(16.dp))
                GoogleSignInButton(signingIn, onSignIn)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.profile_signout),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onSignOut)
                    .padding(vertical = 6.dp),
                style = FitWayType.Link,
                color = FitWayColors.Red,
            )
        }
    }
}

@Composable
private fun GoogleSignInButton(signingIn: Boolean, onSignIn: () -> Unit) {
    FitWayButton(
        text = stringResource(if (signingIn) R.string.profile_signing_in else R.string.profile_signin),
        onClick = onSignIn,
        containerColor = FitWayColors.Ink,
        contentColor = FitWayColors.White,
        textStyle = FitWayType.ButtonAlt,
        enabled = !signingIn,
    )
}

private fun initials(name: String): String =
    name.split(' ').filter { it.isNotBlank() }.let { parts ->
        (parts.firstOrNull()?.take(1).orEmpty() + if (parts.size > 1) parts.last().take(1) else "").uppercase()
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderCard(
    enabled: Boolean,
    minutesOfDay: Int,
    notificationsAllowed: Boolean,
    onToggle: (Boolean) -> Unit,
    onTimeChange: (Int) -> Unit,
    onAllowNotifications: () -> Unit,
) {
    var pickingTime by remember { mutableStateOf(false) }
    Card {
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(value = enabled, role = Role.Switch, onValueChange = onToggle),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.reminders_title), style = FitWayType.CardTitle, color = FitWayColors.Ink)
                Text(
                    text = stringResource(R.string.reminders_message),
                    style = FitWayType.PlanSubtitle,
                    color = FitWayColors.Ink.copy(alpha = 0.5f),
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = enabled,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = FitWayColors.Ink,
                    checkedTrackColor = FitWayColors.Lime,
                    uncheckedThumbColor = FitWayColors.Grey,
                    uncheckedTrackColor = FitWayColors.TrackGrey,
                    uncheckedBorderColor = FitWayColors.Grey,
                ),
            )
        }
        Spacer(Modifier.height(12.dp))
        val changeTime = stringResource(R.string.reminders_change_time)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(FitWayColors.Background)
                .clickable(enabled = enabled, role = Role.Button, onClickLabel = changeTime) { pickingTime = true }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.reminders_time), style = FitWayType.Label, color = FitWayColors.Ink, modifier = Modifier.weight(1f))
            Text(
                text = formatTimeOfDay(minutesOfDay),
                style = FitWayType.Metric,
                color = if (enabled) FitWayColors.Ink else FitWayColors.Ink.copy(alpha = 0.4f),
            )
        }
        if (enabled && !notificationsAllowed) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.reminders_blocked), style = FitWayType.Caption, color = FitWayColors.Red)
            Text(
                text = stringResource(R.string.reminders_allow),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onAllowNotifications)
                    .padding(vertical = 6.dp),
                style = FitWayType.Link,
                color = FitWayColors.Ink,
            )
        }
    }
    if (pickingTime) {
        val pickerState = rememberTimePickerState(
            initialHour = minutesOfDay / 60,
            initialMinute = minutesOfDay % 60,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { pickingTime = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTimeChange(pickerState.hour * 60 + pickerState.minute)
                        pickingTime = false
                    },
                ) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pickingTime = false }) { Text(stringResource(R.string.action_cancel)) }
            },
            title = { Text(stringResource(R.string.reminders_title)) },
            text = { TimeInput(state = pickerState) },
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ProfileScreenPreview() {
    FitWayTheme {
        ProfileScreen(
            state = ProfileUiState(GoogleAccount("João Gomes", "joao@example.com"), true, 7 * 60, false),
            notificationsAllowed = false,
            onSignIn = {},
            onSignOut = {},
            onRemindersToggle = {},
            onReminderTimeChange = {},
            onAllowNotifications = {},
        )
    }
}

@Preview(name = "Perfil sem login", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun ProfileSignedOutPreview() {
    FitWayTheme {
        ProfileScreen(
            state = PreviewData.profileSignedOut,
            notificationsAllowed = true,
            onSignIn = {},
            onSignOut = {},
            onRemindersToggle = {},
            onReminderTimeChange = {},
            onAllowNotifications = {},
        )
    }
}

@Preview(name = "Perfil sem conta Google", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun ProfileLocalPreview() {
    FitWayTheme {
        ProfileScreen(
            state = PreviewData.profileLocal,
            notificationsAllowed = true,
            onSignIn = {},
            onSignOut = {},
            onRemindersToggle = {},
            onReminderTimeChange = {},
            onAllowNotifications = {},
        )
    }
}

@Preview(name = "Cards do Perfil", group = "Itens do Perfil", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 390)
@Composable
private fun ProfileCardsPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AccountCard(PreviewData.profileSignedIn.account, PreviewData.profileSignedIn.name, signingIn = false, onSignIn = {}, onSignOut = {})
            AccountCard(null, PreviewData.profileLocal.name, signingIn = false, onSignIn = {}, onSignOut = {})
            AccountCard(null, "", signingIn = false, onSignIn = {}, onSignOut = {})
            AccountCard(null, "", signingIn = true, onSignIn = {}, onSignOut = {})
            ReminderCard(true, 7 * 60, notificationsAllowed = true, onToggle = {}, onTimeChange = {}, onAllowNotifications = {})
            ReminderCard(true, 7 * 60, notificationsAllowed = false, onToggle = {}, onTimeChange = {}, onAllowNotifications = {})
            ReminderCard(false, 19 * 60 + 30, notificationsAllowed = true, onToggle = {}, onTimeChange = {}, onAllowNotifications = {})
        }
    }
}
