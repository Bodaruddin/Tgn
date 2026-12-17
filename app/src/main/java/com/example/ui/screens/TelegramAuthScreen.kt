package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.TelegramAuthStep
import com.example.data.TelegramAuthUiState
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepPinkBottom
import com.example.ui.theme.GlassBorderPink
import com.example.ui.theme.PinkGlowShadow
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.VividPinkTop

@Composable
fun TelegramAuthScreen(
  authState: TelegramAuthUiState,
  canCancel: Boolean = false,
  onCancel: () -> Unit = {},
  onSubmitPhone: (String) -> Unit,
  onSubmitCode: (String) -> Unit,
  onSubmitRegistration: (String, String) -> Unit,
  onSubmitPassword: (String) -> Unit,
  onContinueDemo: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var phoneInput by remember { mutableStateOf("") }
  var codeInput by remember { mutableStateOf("") }
  var firstNameInput by remember { mutableStateOf("") }
  var lastNameInput by remember { mutableStateOf("") }
  var passwordInput by remember { mutableStateOf("") }

  Box(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars)
      .navigationBarsPadding()
      .imePadding()
      .padding(horizontal = 20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Brand Icon
      Box(
        modifier = Modifier
          .size(72.dp)
          .shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = PinkGlowShadow, spotColor = PinkGlowShadow)
          .clip(RoundedCornerShape(22.dp))
          .background(Brush.linearGradient(listOf(VividPinkTop, PrimaryPink, DeepPinkBottom)))
          .border(1.5.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Send,
          contentDescription = "Fluentgram",
          tint = Color.White,
          modifier = Modifier
            .size(36.dp)
            .rotate(-22f),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "Fluentgram",
          style = MaterialTheme.typography.headlineMedium,
          color = PrimaryText,
        )
        Spacer(modifier = Modifier.width(6.dp))
        VerifiedBadge(size = 18.dp)
      }

      Text(
        text = "Connect or create your Telegram account 💕",
        style = MaterialTheme.typography.bodyMedium,
        color = SecondaryText,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(22.dp))

      LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          when (val step = authState.step) {
            TelegramAuthStep.NeedsApiCredentials -> {
              Icon(
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                tint = PrimaryPink,
                modifier = Modifier.size(34.dp),
              )
              Text(
                text = "Add Your Telegram API Keys",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryText,
                textAlign = TextAlign.Center,
              )
              Text(
                text = "Open the Secrets panel in AI Studio and set TELEGRAM_API_ID and TELEGRAM_API_HASH from my.telegram.org, then rebuild to sign in or create a Telegram account.",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText,
                textAlign = TextAlign.Center,
              )
              Button(
                onClick = onContinueDemo,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("continue_demo_button"),
              ) {
                Text("Explore Demo Dashboard", color = Color.White, fontWeight = FontWeight.Bold)
              }
            }

            TelegramAuthStep.Connecting -> {
              CircularProgressIndicator(color = PrimaryPink)
              Text(
                text = "Connecting to Telegram TDLib...",
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryText,
              )
            }

            TelegramAuthStep.WaitPhoneNumber -> {
              Icon(
                imageVector = Icons.Rounded.Phone,
                contentDescription = null,
                tint = PrimaryPink,
                modifier = Modifier.size(30.dp),
              )
              Text(
                text = "Sign In or Create Account",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryText,
              )
              Text(
                text = "Enter your phone number with country code. New numbers can register right after code verification.",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
                textAlign = TextAlign.Center,
              )
              OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it },
                label = { Text("Phone Number") },
                placeholder = { Text("+1 555 123 4567") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = PrimaryPink,
                  unfocusedBorderColor = GlassBorderPink,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("telegram_phone_input"),
              )
              Button(
                onClick = { onSubmitPhone(phoneInput) },
                enabled = phoneInput.isNotBlank() && !authState.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("telegram_send_code_button"),
              ) {
                if (authState.isSubmitting) {
                  CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                  Text("Send Verification Code", color = Color.White, fontWeight = FontWeight.Bold)
                }
              }
            }

            is TelegramAuthStep.WaitCode -> {
              Icon(
                imageVector = Icons.Rounded.Sms,
                contentDescription = null,
                tint = PrimaryPink,
                modifier = Modifier.size(30.dp),
              )
              Text(
                text = "Verification Code",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryText,
              )
              Text(
                text = step.codeHint,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
                textAlign = TextAlign.Center,
              )
              OutlinedTextField(
                value = codeInput,
                onValueChange = { codeInput = it },
                label = { Text("5-digit code") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = PrimaryPink,
                  unfocusedBorderColor = GlassBorderPink,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("telegram_code_input"),
              )
              Button(
                onClick = { onSubmitCode(codeInput) },
                enabled = codeInput.isNotBlank() && !authState.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("telegram_verify_code_button"),
              ) {
                Text("Verify Code", color = Color.White, fontWeight = FontWeight.Bold)
              }
            }

            is TelegramAuthStep.WaitRegistration -> {
              Icon(
                imageVector = Icons.Rounded.PersonAdd,
                contentDescription = null,
                tint = PrimaryPink,
                modifier = Modifier.size(30.dp),
              )
              Text(
                text = "Create Telegram Account",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryText,
              )
              OutlinedTextField(
                value = firstNameInput,
                onValueChange = { firstNameInput = it },
                label = { Text("First Name") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("telegram_register_first_name"),
              )
              OutlinedTextField(
                value = lastNameInput,
                onValueChange = { lastNameInput = it },
                label = { Text("Last Name (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
              )
              Button(
                onClick = { onSubmitRegistration(firstNameInput, lastNameInput) },
                enabled = firstNameInput.isNotBlank() && !authState.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("telegram_register_submit"),
              ) {
                Text("Create Account", color = Color.White, fontWeight = FontWeight.Bold)
              }
            }

            is TelegramAuthStep.WaitPassword -> {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = PrimaryPink,
                modifier = Modifier.size(30.dp),
              )
              Text(
                text = "Two-Step Verification",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryText,
              )
              if (step.hint.isNotBlank()) {
                Text(
                  text = "Hint: ${step.hint}",
                  style = MaterialTheme.typography.bodySmall,
                  color = SecondaryText,
                )
              }
              OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("Cloud Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("telegram_password_input"),
              )
              Button(
                onClick = { onSubmitPassword(passwordInput) },
                enabled = passwordInput.isNotBlank() && !authState.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("telegram_password_submit"),
              ) {
                Text("Unlock Account", color = Color.White, fontWeight = FontWeight.Bold)
              }
            }

            TelegramAuthStep.Ready -> {
              CircularProgressIndicator(color = PrimaryPink)
            }
          }

          authState.errorMessage?.let { error ->
            Text(
              text = error,
              style = MaterialTheme.typography.bodySmall,
              color = DangerRed,
              textAlign = TextAlign.Center,
            )
          }

          if (canCancel) {
            TextButton(
              onClick = onCancel,
              modifier = Modifier.testTag("cancel_add_account_button"),
            ) {
              Text("Cancel & Switch Back", color = PrimaryPink, fontWeight = FontWeight.SemiBold)
            }
          } else if (authState.step !is TelegramAuthStep.NeedsApiCredentials && authState.step !is TelegramAuthStep.Ready) {
            TextButton(onClick = onContinueDemo) {
              Text("Preview Demo Mode Instead", color = PrimaryPink)
            }
          }
        }
      }

      if (authState.step is TelegramAuthStep.NeedsApiCredentials) {
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
          onClick = onContinueDemo,
          shape = RoundedCornerShape(20.dp),
        ) {
          Text("Back to Demo", color = PrimaryText)
        }
      }
    }
  }
}
