
package ucb.edu.bo.signin.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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
import proyecto.shared.generated.resources.signin_tagline
import proyecto.shared.generated.resources.signin_title
import ucb.edu.bo.core.designsystem.BreakUColors
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.DarkBreakUColors
import ucb.edu.bo.core.designsystem.DsThemeMode
import ucb.edu.bo.core.designsystem.HighContrastBreakUColors
import ucb.edu.bo.core.designsystem.LightBreakUColors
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

    val style = loginStyle(BreakUTheme.colors)

    val statusBarHeight = WindowInsets.statusBars.getTop(LocalDensity.current)

    val scrollState = rememberScrollState()

    LightStatusBarIcons(darkIconsOnExit = BreakUTheme.colors == LightBreakUColors)

    val submit = {
        focusManager.clearFocus()
        onEvent(SignInEvent.OnSubmit)
    }

    BoxWithConstraints(
        modifier = Modifier
            .extendUpwards(statusBarHeight)
            .fillMaxSize()
            .drawWithContent {
                drawContent()
                if (scrollState.value > 0) {
                    drawRect(style.band, size = Size(size.width, statusBarHeight.toFloat()))
                }
            }
            .consumeWindowInsets(WindowInsets.navigationBars)
            .imePadding(),
    ) {
        val bandHeight = maxHeight * BandFraction
        val sheetHeight = maxHeight - bandHeight + SheetOverlap

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(-SheetOverlap),
        ) {
            BrandBand(style = style, minHeight = bandHeight)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = sheetHeight)
                    .shadow(style.sheetElevation, SheetShape)
                    .background(BreakUTheme.colors.surface, SheetShape)
                    .outline(style.border, SheetShape)
                    .padding(BreakUTheme.spacing.extraLarge),
                verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(Res.string.signin_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = BreakUTheme.colors.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                )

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
                        leadingIcon = {
                            Icon(Icons.Filled.Email, contentDescription = null)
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
                        leadingIcon = {
                            Icon(Icons.Filled.Lock, contentDescription = null)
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
                        modifier = Modifier
                            .testTag("login_submit")
                            .shadow(
                                if (state.isLoading) 0.dp else style.buttonElevation,
                                RoundedCornerShape(BreakUTheme.radius.medium),
                            ),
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
    }
}

private data class LoginStyle(
    val band: Color,
    val bandMode: DsThemeMode,
    val decoration: Color?,
    val border: Color?,
    val sheetElevation: Dp,
    val buttonElevation: Dp,
)

private fun loginStyle(colors: BreakUColors): LoginStyle = when (colors) {
    HighContrastBreakUColors -> LoginStyle(
        band = colors.background,
        bandMode = DsThemeMode.HIGH_CONTRAST,
        decoration = null,
        border = colors.outline,
        sheetElevation = 0.dp,
        buttonElevation = 0.dp,
    )
    DarkBreakUColors -> LoginStyle(
        band = colors.onPrimary,
        bandMode = DsThemeMode.DARK,
        decoration = colors.social.accent,
        border = null,
        sheetElevation = 0.dp,
        buttonElevation = 0.dp,
    )
    else -> LoginStyle(
        band = colors.primary,
        bandMode = DsThemeMode.DARK,
        decoration = colors.social.accent,
        border = null,
        sheetElevation = 12.dp,
        buttonElevation = 6.dp,
    )
}

private fun Modifier.extendUpwards(height: Int): Modifier = layout { measurable, constraints ->
    val extended = constraints.maxHeight + height
    val placeable = measurable.measure(constraints.copy(minHeight = extended, maxHeight = extended))
    layout(placeable.width, constraints.maxHeight) {
        placeable.place(0, -height)
    }
}

private fun Modifier.outline(color: Color?, shape: Shape): Modifier =
    if (color == null) this else border(1.dp, color, shape)

private fun Modifier.decorationCircles(color: Color?): Modifier =
    if (color == null) {
        this
    } else {
        clipToBounds().drawBehind {
            val soft = color.copy(alpha = DecorationAlpha)
            drawCircle(soft, radius = 72.dp.toPx(), center = Offset(size.width, 0f))
            drawCircle(soft, radius = 56.dp.toPx(), center = Offset(0f, size.height - SheetOverlap.toPx()))
        }
    }

@Composable
private fun BrandBand(style: LoginStyle, minHeight: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .background(style.band)
            .decorationCircles(style.decoration)
            .outline(style.border, RectangleShape),
        contentAlignment = Alignment.Center,
    ) {
        BreakUTheme(style.bandMode) {
            Box(Modifier.statusBarsPadding()) {
                LoginHeader()
            }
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
                .padding(BreakUTheme.spacing.extraLarge)
                .padding(bottom = SheetOverlap),
            verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BreakULogo(modifier = Modifier.fillMaxWidth(), markSize = HeaderMarkSize)

            Text(
                stringResource(Res.string.signin_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = BreakUTheme.colors.onBackground,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private const val HeaderEnterMillis = 450

private const val BandFraction = 0.37f

private const val DecorationAlpha = 0.25f

private val HeaderMarkSize = 64.dp

private val SheetOverlap = 26.dp

private val SheetShape = RoundedCornerShape(topStart = SheetOverlap, topEnd = SheetOverlap)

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
