package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// region component:FormWizard
/**
 * Three-step signup: Account (email), Profile (name, age 18–120), Review.
 * All fields live above the steps, so Back never loses input. Next is
 * enabled only when the current step is valid; errors show for non-empty
 * invalid input. Submit on Review shows a confirmation.
 */
@Composable
fun FormWizard() {
    var step by remember { mutableIntStateOf(1) }
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var done by remember { mutableStateOf(false) }

    val emailOk = isValidEmail(email)
    val ageOk = age.toIntOrNull()?.let { it in 18..120 } == true
    val stepValid = when (step) {
        1 -> emailOk
        2 -> name.isNotBlank() && ageOk
        else -> true
    }

    if (done) {
        Text("Account created for ${name.trim()}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("wiz-done"))
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Step $step of 3", style = MaterialTheme.typography.labelLarge, modifier = Modifier.testTag("wiz-step"))
        LinearProgressIndicator(progress = { step / 3f }, modifier = Modifier.fillMaxWidth())
        when (step) {
            1 -> {
                OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true,
                    isError = email.isNotEmpty() && !emailOk, modifier = Modifier.fillMaxWidth().testTag("wiz-email"))
                if (email.isNotEmpty() && !emailOk) Text("Enter a valid email", color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("wiz-error"))
            }
            2 -> {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("wiz-name"))
                OutlinedTextField(age, { age = it.filter { c -> c.isDigit() }.take(3) }, label = { Text("Age") }, singleLine = true,
                    isError = age.isNotEmpty() && !ageOk,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("wiz-age"))
                if (age.isNotEmpty() && !ageOk) Text("Age must be 18–120", color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("wiz-error"))
            }
            else -> Text(
                "Email: ${email.trim()}\nName: ${name.trim()}\nAge: $age",
                modifier = Modifier.testTag("wiz-summary"),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { step-- }, enabled = step > 1, modifier = Modifier.testTag("wiz-back")) { Text("Back") }
            if (step < 3) {
                Button(onClick = { step++ }, enabled = stepValid, modifier = Modifier.testTag("wiz-next")) { Text("Next") }
            } else {
                Button(onClick = { done = true }, modifier = Modifier.testTag("wiz-submit")) { Text("Submit") }
            }
        }
    }
}
// endregion
