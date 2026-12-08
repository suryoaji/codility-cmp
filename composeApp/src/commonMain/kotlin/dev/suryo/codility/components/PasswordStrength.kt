package dev.suryo.codility.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

val PASSWORD_RULES: List<Triple<String, String, (String) -> Boolean>> = listOf(
    Triple("rule-length", "At least 8 characters", { it.length >= 8 }),
    Triple("rule-digit", "Contains a digit", { p -> p.any { it.isDigit() } }),
    Triple("rule-upper", "Contains an uppercase letter", { p -> p.any { it.isUpperCase() } }),
    Triple("rule-symbol", "Contains a symbol", { p -> p.any { !it.isLetterOrDigit() && !it.isWhitespace() } }),
)

fun passwordStrength(password: String): String {
    if (password.isEmpty()) return "Enter a password"
    return when (PASSWORD_RULES.count { it.third(password) }) {
        0, 1 -> "Weak"
        2, 3 -> "Medium"
        else -> "Strong"
    }
}

// region component:PasswordStrength
/**
 * Password field with a live checklist and a Weak / Medium / Strong label
 * (0–1, 2–3, 4 rules met). Show/Hide toggles masking.
 */
@Composable
fun PasswordStrength() {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    val met = PASSWORD_RULES.count { it.third(password) }
    val label = passwordStrength(password)
    val progress by animateFloatAsState(met / PASSWORD_RULES.size.toFloat())
    val color = when (label) {
        "Strong" -> Color(0xFF2E7D32)
        "Medium" -> Color(0xFFF9A825)
        else -> MaterialTheme.colorScheme.error
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { visible = !visible }, modifier = Modifier.testTag("password-toggle")) {
                    Text(if (visible) "Hide" else "Show")
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("password-input"),
        )
        LinearProgressIndicator(progress = { progress }, color = color, modifier = Modifier.fillMaxWidth())
        Text(label, color = color, style = MaterialTheme.typography.titleSmall, modifier = Modifier.testTag("strength-label"))
        PASSWORD_RULES.forEach { (tag, text, check) ->
            val ok = check(password)
            Text(
                (if (ok) "✓ " else "○ ") + text,
                color = if (ok) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag(tag).semantics { selected = ok },
            )
        }
    }
}
// endregion
