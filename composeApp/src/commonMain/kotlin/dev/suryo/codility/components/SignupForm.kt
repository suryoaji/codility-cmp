package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

fun isValidEmail(email: String): Boolean = EMAIL.matches(email.trim())

// region component:SignupForm
/**
 * Email + password + confirm. Each error shows only once its field is
 * non-empty and invalid. Submit is enabled only when everything is valid
 * and replaces the form with "Welcome, <email>".
 */
@Composable
fun SignupForm() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf<String?>(null) }

    val emailOk = isValidEmail(email)
    val passwordOk = password.length >= 8
    val confirmOk = confirm == password && confirm.isNotEmpty()

    submitted?.let {
        Text("Welcome, $it", style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("signup-success"))
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true,
            isError = email.isNotEmpty() && !emailOk,
            modifier = Modifier.fillMaxWidth().testTag("email-input"),
        )
        if (email.isNotEmpty() && !emailOk) ErrorText("Enter a valid email", "email-error")
        OutlinedTextField(
            value = password, onValueChange = { password = it }, label = { Text("Password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(), isError = password.isNotEmpty() && !passwordOk,
            modifier = Modifier.fillMaxWidth().testTag("password-input"),
        )
        if (password.isNotEmpty() && !passwordOk) ErrorText("At least 8 characters", "password-error")
        OutlinedTextField(
            value = confirm, onValueChange = { confirm = it }, label = { Text("Confirm password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(), isError = confirm.isNotEmpty() && !confirmOk,
            modifier = Modifier.fillMaxWidth().testTag("confirm-input"),
        )
        if (confirm.isNotEmpty() && !confirmOk) ErrorText("Passwords don't match", "confirm-error")
        Button(
            onClick = { submitted = email.trim() },
            enabled = emailOk && passwordOk && confirmOk,
            modifier = Modifier.fillMaxWidth().testTag("submit"),
        ) { Text("Create account") }
    }
}

@Composable
private fun ErrorText(text: String, tag: String) {
    Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag(tag))
}
// endregion
