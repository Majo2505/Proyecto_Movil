
package ucb.edu.bo.register.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.*
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.components.PrimaryButton
import ucb.edu.bo.register.domain.RegisterValidationError
import ucb.edu.bo.register.domain.validateRegistration
import ucb.edu.bo.signin.domain.vo.Password

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: RegisterViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var validationError by remember {
        mutableStateOf<RegisterValidationError?>(null)
    }

    val focusManager = LocalFocusManager.current

    val submit = {
        if (!state.isLoading) {
            focusManager.clearFocus()

            validationError = validateRegistration(
                state.email,
                state.password,
                state.confirmPassword,
            )

            if (validationError == null) {
                viewModel.emitEvent(RegisterEvent.OnSubmit)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                RegisterEffect.NavigateToHome -> onNavigateToHome()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
        Text(
            text = "BreakU",
            style = MaterialTheme.typography.headlineLarge,
            color = BreakUTheme.colors.primary,
            textAlign = TextAlign.Center,
        )

        Text(
            text = stringResource(Res.string.register_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(
                bottom = BreakUTheme.spacing.medium,
            ),
        )

        OutlinedTextField(
            value = state.email,
            onValueChange = {
                validationError = null
                viewModel.emitEvent(RegisterEvent.OnEmailChange(it))
            },
            label = {
                Text(stringResource(Res.string.signin_email_label))
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            enabled = !state.isLoading,
            isError = validationError ==
                    RegisterValidationError.INVALID_EMAIL,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.password,
            onValueChange = {
                validationError = null
                viewModel.emitEvent(RegisterEvent.OnPasswordChange(it))
            },
            label = {
                Text(stringResource(Res.string.signin_password_label))
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    },
                    enabled = !state.isLoading,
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
                imeAction = ImeAction.Next,
            ),
            enabled = !state.isLoading,
            isError = validationError ==
                    RegisterValidationError.SHORT_PASSWORD,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.confirmPassword,
            onValueChange = {
                validationError = null
                viewModel.emitEvent(
                    RegisterEvent.OnConfirmPasswordChange(it)
                )
            },
            label = {
                Text(
                    stringResource(
                        Res.string.register_confirm_password
                    )
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        confirmPasswordVisible =
                            !confirmPasswordVisible
                    },
                    enabled = !state.isLoading,
                ) {
                    Icon(
                        imageVector = if (confirmPasswordVisible)
                            Icons.Filled.VisibilityOff
                        else
                            Icons.Filled.Visibility,
                        contentDescription = stringResource(
                            if (confirmPasswordVisible)
                                Res.string.signin_hide_password
                            else
                                Res.string.signin_show_password,
                        ),
                    )
                }
            },
            visualTransformation = if (confirmPasswordVisible)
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
            enabled = !state.isLoading,
            isError = validationError ==
                    RegisterValidationError.PASSWORD_MISMATCH,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        val errorMessage = when (validationError) {
            RegisterValidationError.INVALID_EMAIL ->
                stringResource(
                    Res.string.signin_error_invalid_email
                )

            RegisterValidationError.SHORT_PASSWORD ->
                stringResource(
                    Res.string.signin_error_short_password,
                    Password.MIN_LENGTH,
                )

            RegisterValidationError.PASSWORD_MISMATCH ->
                stringResource(
                    Res.string.register_error_password_mismatch
                )

            null -> null
        }

        val displayedError = errorMessage ?: state.error

        if (displayedError != null) {
            Text(
                text = displayedError,
                color = BreakUTheme.colors.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        PrimaryButton(
            text = stringResource(
                if (state.isLoading)
                    Res.string.register_submit_loading
                else
                    Res.string.register_submit_button
            ),
            onClick = submit,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        )

        TextButton(
            onClick = onNavigateToLogin,
            enabled = !state.isLoading,
        ) {
            Text(
                text = stringResource(
                    Res.string.register_go_to_login
                ),
                color = BreakUTheme.colors.primary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
