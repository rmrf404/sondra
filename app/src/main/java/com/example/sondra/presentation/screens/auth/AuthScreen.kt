package com.example.sondra.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CustomCredential
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.sondra.R
import com.example.sondra.presentation.theme.JetBrainsMonoFontFamily
import com.example.sondra.presentation.theme.MutedText
import com.example.sondra.presentation.theme.SpaceGroteskFamily
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) onAuthSuccess()
    }

    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    // Bug 1 fix: moved to top level — must not be inside a conditional block
    var linkPassword by remember { mutableStateOf("") }
    var resetEmail by remember { mutableStateOf("") }

    val orDashColor = colorScheme.onBackground.copy(alpha = 0.18f)

    if (uiState.resetDialogOpen) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissResetDialog() },
            title = { Text("Reset Password", fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    if (uiState.resetEmailSent) {
                        Text(
                            "Check your inbox. A reset link has been sent to $resetEmail.",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp
                        )
                    } else {
                        Text(
                            "Enter the email address associated with your account.",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        IndustrialTextField(
                            value = resetEmail,
                            onValueChange = { resetEmail = it },
                            placeholder = "user@domain.io"
                        )
                        uiState.error?.let { error ->
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = error,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Text(
                    text = if (uiState.resetEmailSent) "DONE" else "SEND →",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(
                        enabled = uiState.resetEmailSent || (!uiState.isLoading && resetEmail.isNotBlank())
                    ) {
                        if (uiState.resetEmailSent) viewModel.dismissResetDialog()
                        else viewModel.sendPasswordReset(resetEmail)
                    }
                )
            },
            dismissButton = {
                if (!uiState.resetEmailSent) {
                    Text(
                        "CANCEL",
                        fontFamily = JetBrainsMonoFontFamily,
                        modifier = Modifier.clickable { viewModel.dismissResetDialog() }
                    )
                }
            }
        )
    }

    // Bug 3 fix: error shown inside the dialog, not below it
    if (uiState.linkingRequired) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissLinking(); linkPassword = "" },
            title = { Text("Link Accounts", fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "An account already exists with ${uiState.pendingLinkEmail}. Enter your password to link Google sign-in.",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    IndustrialTextField(
                        value = linkPassword,
                        onValueChange = { linkPassword = it },
                        placeholder = "password",
                        visualTransformation = PasswordVisualTransformation()
                    )
                    uiState.error?.let { error ->
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = error,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Text(
                    "LINK →",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(enabled = linkPassword.isNotBlank()) {
                        viewModel.linkGoogleAccount(linkPassword)
                        linkPassword = ""
                    }
                )
            },
            dismissButton = {
                Text(
                    "CANCEL",
                    fontFamily = JetBrainsMonoFontFamily,
                    modifier = Modifier.clickable { viewModel.dismissLinking(); linkPassword = "" }
                )
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(Modifier.height(48.dp))

            // Main title
            Text(
                text = "SONDRA",
                fontFamily = SpaceGroteskFamily,
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground,
                letterSpacing = (-1).sp,
                lineHeight = 52.sp
            )

            Spacer(Modifier.height(24.dp))

            // Tab switcher: SIGN IN / REGISTER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // SIGN IN tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .background(if (!isSignUp) colorScheme.onBackground else Color.Transparent)
                        .border(1.dp, if (isSignUp) colorScheme.onBackground.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { isSignUp = false },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SIGN IN",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!isSignUp) colorScheme.background else MutedText,
                        letterSpacing = 2.sp
                    )
                }
                // REGISTER tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .background(if (isSignUp) colorScheme.onBackground else Color.Transparent)
                        .border(1.dp, if (!isSignUp) colorScheme.onBackground.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { isSignUp = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "REGISTER",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSignUp) colorScheme.background else MutedText,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            IndustrialTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = "user@domain.io"
            )

            Spacer(Modifier.height(20.dp))

            IndustrialTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "••••••••••",
                visualTransformation = PasswordVisualTransformation()
            )

            uiState.error?.let { error ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = error,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (!isSignUp) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "FORGOT PASSWORD?",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = MutedText,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .clickable {
                            resetEmail = email
                            viewModel.openResetDialog()
                        }
                        .padding(vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(32.dp))

            // Primary CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(if (!uiState.isLoading) colorScheme.onBackground else Color(0xFF444444))
                    .clickable(enabled = !uiState.isLoading && email.isNotBlank() && password.isNotBlank()) {
                        if (isSignUp) viewModel.signUpWithEmail(email, password)
                        else viewModel.signInWithEmail(email, password)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isSignUp) "REGISTER →" else "SIGN IN →",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.background,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            // OR divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .drawBehind {
                            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                            drawLine(
                                color = orDashColor,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = dash
                            )
                        }
                )
                Text(
                    text = "— OR —",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = MutedText,
                    letterSpacing = 1.5.sp
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .drawBehind {
                            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                            drawLine(
                                color = orDashColor,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = dash
                            )
                        }
                )
            }

            Spacer(Modifier.height(20.dp))

            // Google button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(colorScheme.surface)
                    .border(1.dp, colorScheme.onBackground.copy(alpha = 0.15f))
                    .clickable(enabled = !uiState.isLoading) {
                        scope.launch {
                            try {
                                val googleIdOption = GetGoogleIdOption.Builder()
                                    .setFilterByAuthorizedAccounts(false)
                                    .setServerClientId(context.getString(R.string.default_web_client_id))
                                    .build()
                                val request = GetCredentialRequest.Builder()
                                    .addCredentialOption(googleIdOption)
                                    .build()
                                val result = credentialManager.getCredential(context, request)
                                // Bug 2 fix: check credential type before parsing
                                val credential = result.credential
                                if (credential is CustomCredential &&
                                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                    try {
                                        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                        viewModel.signInWithGoogle(googleIdTokenCredential.idToken, googleIdTokenCredential.id)
                                    } catch (e: GoogleIdTokenParsingException) {
                                        // malformed token, ignore
                                    }
                                }
                            } catch (e: GetCredentialException) {
                                // sign-in failed/cancelled
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CONTINUE WITH GOOGLE",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onBackground,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
private fun IndustrialTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    val colorScheme = MaterialTheme.colorScheme
    val underlineColor = colorScheme.onBackground
    val placeholderColor = colorScheme.onBackground.copy(alpha = 0.3f)
    val cursorColor = colorScheme.onBackground

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .drawBehind {
                drawLine(
                    color = underlineColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
            .padding(bottom = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 14.sp,
                color = placeholderColor
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 14.sp,
                color = colorScheme.onBackground
            ),
            cursorBrush = SolidColor(cursorColor),
            visualTransformation = visualTransformation,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
