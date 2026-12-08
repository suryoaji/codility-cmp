package dev.suryo.codility.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// region component:OtpInput
/**
 * 6-digit code entry. One hidden text field drives six boxes, which gives
 * auto-advance, backspace-to-previous and paste-fills-all for free (the
 * classic pitfall is six separate fields juggling focus). Non-digits are
 * dropped. A full code is checked at once: correct → "Verified", wrong →
 * "Wrong code" and the boxes clear for another try.
 */
@Composable
fun OtpInput(length: Int = 6, correctCode: String = "123456") {
    var code by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Enter the $length-digit code") }

    fun onInput(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(length)
        if (digits.length == length) {
            if (digits == correctCode) {
                code = digits
                status = "Verified"
            } else {
                code = ""
                status = "Wrong code, try again"
            }
        } else {
            code = digits
            status = "Enter the $length-digit code"
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BasicTextField(
            value = code,
            onValueChange = ::onInput,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.testTag("otp-field"),
            decorationBox = { inner ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(length) { i ->
                        val active = i == code.length
                        Box(
                            Modifier.size(42.dp, 52.dp).border(
                                if (active) 2.dp else 1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(8.dp),
                            ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(code.getOrNull(i)?.toString() ?: "", fontSize = 22.sp, modifier = Modifier.testTag("otp-box-$i"))
                        }
                    }
                }
                Box(Modifier.alpha(0f).size(1.dp)) { inner() } // the real (invisible) input
            },
        )
        Text(
            status,
            color = when {
                status == "Verified" -> MaterialTheme.colorScheme.primary
                status.startsWith("Wrong") -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.testTag("otp-status"),
        )
        TextButton(onClick = { onInput("") }, modifier = Modifier.testTag("otp-clear")) { Text("Clear") }
    }
}
// endregion
