package ucb.edu.bo.register.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.*
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.components.PrimaryButton
import ucb.edu.bo.register.domain.RegisterValidationError
import ucb.edu.bo.register.domain.validateRegistration
import ucb.edu.bo.signin.domain.vo.Password

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegister: (String, String, String) -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var validationError by remember {
        mutableStateOf<RegisterValidationError?>(null)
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
            value = email,
            onValueChange = { email = it },
            label = {
                Text(stringResource(Res.string.signin_email_label))
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            isError = validationError == RegisterValidationError.INVALID_EMAIL,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = {
                Text(stringResource(Res.string.signin_password_label))
            },
            trailingIcon = {
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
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
            isError = validationError == RegisterValidationError.SHORT_PASSWORD,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),

        )

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = {
                Text(stringResource(Res.string.register_confirm_password))
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        confirmPasswordVisible = !confirmPasswordVisible
                    },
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
            isError = validationError == RegisterValidationError.PASSWORD_MISMATCH,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),

        )
        val errorMessage = when (validationError) {
            RegisterValidationError.INVALID_EMAIL ->
                stringResource(Res.string.signin_error_invalid_email)

            RegisterValidationError.SHORT_PASSWORD ->
                stringResource(
                    Res.string.signin_error_short_password,
                    Password.MIN_LENGTH,
                )

            RegisterValidationError.PASSWORD_MISMATCH ->
                stringResource(Res.string.register_error_password_mismatch)

            null -> null
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = BreakUTheme.colors.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        PrimaryButton(
            text = stringResource(Res.string.register_submit_button),
            onClick = {
                validationError = validateRegistration(
                    email,
                    password,
                    confirmPassword,
                )

                if (validationError == null) {
                    onRegister(
                        email.trim().lowercase(),
                        password,
                        confirmPassword,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        TextButton(onClick = onNavigateToLogin) {
            Text(
                text = stringResource(Res.string.register_go_to_login),
                color = BreakUTheme.colors.primary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
