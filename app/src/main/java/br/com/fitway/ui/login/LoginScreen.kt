package br.com.fitway.ui.login

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.ui.components.FitWayButton
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.navigationBarsAtLeast
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.profile.ProfileUiState
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import kotlinx.coroutines.flow.Flow

@Composable
fun SignInRoute(
    state: ProfileUiState,
    errorMessages: Flow<Int>,
    onGoogleSignIn: (Context) -> Unit,
    onContinueWithName: (String) -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(errorMessages) {
        errorMessages.collect { snackbarHostState.showSnackbar(context.getString(it)) }
    }
    LoginScreen(
        state = state,
        onGoogleSignIn = { onGoogleSignIn(context) },
        onContinueWithName = onContinueWithName,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun LoginScreen(
    state: ProfileUiState,
    onGoogleSignIn: () -> Unit,
    onContinueWithName: (String) -> Unit,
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(statusBarsAtLeast(40.dp))
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(40.dp))
            Box(
                Modifier
                    .size(129.dp, 23.dp)
                    .background(FitWayColors.Lime),
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.login_title),
                modifier = Modifier.semantics { heading() },
                style = FitWayType.StoryTitle,
                color = FitWayColors.Ink,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.login_message),
                style = FitWayType.Body,
                color = FitWayColors.Ink.copy(alpha = 0.6f),
            )
            Spacer(Modifier.height(32.dp))
            FitWayButton(
                text = stringResource(if (state.signingIn) R.string.profile_signing_in else R.string.profile_signin),
                onClick = onGoogleSignIn,
                containerColor = FitWayColors.Ink,
                contentColor = FitWayColors.White,
                textStyle = FitWayType.ButtonAlt,
                enabled = !state.signingIn,
            )
            if (state.googleUnavailable) {
                Spacer(Modifier.height(32.dp))
                NameCard(onContinueWithName)
            }
            Spacer(Modifier.height(24.dp))
            Spacer(Modifier.windowInsetsBottomHeight(navigationBarsAtLeast(24.dp)))
        }
        SnackbarHost(
            snackbarHostState,
            Modifier
                .align(Alignment.BottomCenter)
                .imePadding()
                .windowInsetsPadding(navigationBarsAtLeast(24.dp))
                .padding(horizontal = 20.dp),
        )
    }
}

@Composable
private fun NameCard(onContinue: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    val submit = { onContinue(name) }
    Column(
        Modifier
            .fillMaxWidth()
            .background(FitWayColors.White, RoundedCornerShape(23.dp))
            .padding(20.dp),
    ) {
        Text(stringResource(R.string.login_name_title), style = FitWayType.CardTitle, color = FitWayColors.Ink)
        Text(
            text = stringResource(R.string.login_name_message),
            style = FitWayType.PlanSubtitle,
            color = FitWayColors.Ink.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = UserProfile.limitName(it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.login_name_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FitWayColors.Ink,
                focusedLabelColor = FitWayColors.Ink,
                cursorColor = FitWayColors.Ink,
            ),
        )
        Spacer(Modifier.height(16.dp))
        FitWayButton(text = stringResource(R.string.login_name_continue), onClick = submit, enabled = name.isNotBlank())
    }
}

@Preview(name = "Login", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun LoginScreenPreview() {
    FitWayTheme { LoginScreen(PreviewData.profileSignedOut, onGoogleSignIn = {}, onContinueWithName = {}) }
}

@Preview(name = "Login sem Google disponível", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun LoginGoogleUnavailablePreview() {
    FitWayTheme { LoginScreen(PreviewData.loginGoogleUnavailable, onGoogleSignIn = {}, onContinueWithName = {}) }
}

@Preview(name = "Cartão do nome", group = "Itens do Login", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 390)
@Composable
private fun NameCardPreview() {
    FitWayTheme { Box(Modifier.padding(20.dp)) { NameCard(onContinue = {}) } }
}
