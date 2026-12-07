
package ucb.edu.bo.signin.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.register_go_to_register
import proyecto.shared.generated.resources.signin_email_label
import proyecto.shared.generated.resources.signin_hide_password
import proyecto.shared.generated.resources.signin_password_label
import proyecto.shared.generated.resources.signin_show_password
import proyecto.shared.generated.resources.signin_submit_button
import proyecto.shared.generated.resources.signin_submit_loading
import proyecto.shared.generated.resources.signin_subtitle
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.components.BreakULogo
import ucb.edu.bo.core.designsystem.components.PrimaryButton

@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: SignInViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SignInEffect.NavigateToHome -> onNavigateToHome()
            }
        }
    }

    LoginContent(
        state = state,
        onEvent = viewModel::emitEvent,
        onNavigateToRegister = onNavigateToRegister,
    )
}

@Composable
fun LoginContent(
    state: SignInState,
    onEvent: (SignInEvent) -> Unit,
    onNavigateToRegister: () -> Unit = {},
) {
    var passwordVisible by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    val submit = {
        focusManager.clearFocus()
        onEvent(SignInEvent.OnSubmit)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(WindowInsets.navigationBars)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = BreakUTheme.spacing.large,
                vertical = BreakUTheme.spacing.large,
            ),
        verticalArrangement = Arrangement.spacedBy(
            BreakUTheme.spacing.medium,
            Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LoginHeader()

        Column(
            verticalArrangement = Arrangement.spacedBy(
                BreakUTheme.spacing.extraSmall,
            ),
        ) {
            OutlinedTextField(
                value = state.email,
                onValueChange = {
                    onEvent(SignInEvent.OnEmailChange(it))
                },
                label = {
                    Text(stringResource(Res.string.signin_email_label))
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                singleLine = true,
                enabled = !state.isLoading,
                isError = state.errorField == SignInField.EMAIL,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_email"),
            )

            if (state.errorField == SignInField.EMAIL) {
                LoginError(state.error)
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(
                BreakUTheme.spacing.extraSmall,
            ),
        ) {
            OutlinedTextField(
                value = state.password,
                onValueChange = {
                    onEvent(SignInEvent.OnPasswordChange(it))
                },
                label = {
                    Text(
                        stringResource(Res.string.signin_password_label)
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        },
                        modifier = Modifier.testTag("login_toggle_password"),
                    ) {
                        Icon(
                            imageVector = if (passwordVisible)
                                Icons.Filled.VisibilityOff
                            else
                                Icons.Filled.Visibility,
                            contentDescription = stringResource(
                                if (passwordVisible)
                                    Res.string.signin_hide_password
                                else
                                    Res.string.signin_show_password,
                            ),
                        )
                    }
                },
                visualTransformation = if (passwordVisible)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { submit() },
                ),
                singleLine = true,
                enabled = !state.isLoading,
                isError = state.errorField == SignInField.PASSWORD,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_password"),
            )

            if (state.errorField != SignInField.EMAIL) {
                LoginError(state.error)
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = BreakUTheme.spacing.small),
        ) {
            PrimaryButton(
                text = stringResource(
                    if (state.isLoading)
                        Res.string.signin_submit_loading
                    else
                        Res.string.signin_submit_button,
                ),
                onClick = submit,
                enabled = !state.isLoading,
                modifier = Modifier.testTag("login_submit"),
            )

            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = BreakUTheme.spacing.large)
                        .size(20.dp),
                    color = BreakUTheme.colors.primary,
                    strokeWidth = 2.dp,
                )
            }
        }

        TextButton(
            onClick = onNavigateToRegister,
            enabled = !state.isLoading,
        ) {
            Text(
                text = stringResource(
                    Res.string.register_go_to_register,
                ),
                color = BreakUTheme.colors.primary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LoginHeader() {
    val visibility = remember { MutableTransitionState(false).apply { targetState = true } }

    AnimatedVisibility(
        visibleState = visibility,
        enter = fadeIn(tween(HeaderEnterMillis)) +
            slideInVertically(tween(HeaderEnterMillis)) { it / 4 },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = BreakUTheme.spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.large),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BreakULogo(modifier = Modifier.fillMaxWidth(), markSize = HeaderMarkSize)

            Text(
                stringResource(Res.string.signin_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = BreakUTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private const val HeaderEnterMillis = 450

private val HeaderMarkSize = 64.dp

@Composable
private fun LoginError(message: String?) {
    if (message == null) return

    Text(
        message,
        style = MaterialTheme.typography.bodySmall,
        color = BreakUTheme.colors.error,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BreakUTheme.spacing.large)
            .testTag("login_error"),
    )
}
