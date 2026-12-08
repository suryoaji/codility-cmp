package dev.suryo.codility

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun rememberCodeColors(): CodeColors {
    val dark = isSystemInDarkTheme()
    return remember(dark) {
        if (dark) {
            CodeColors(
                keyword = Color(0xFFCC7832), string = Color(0xFF6A8759), number = Color(0xFF6897BB),
                comment = Color(0xFF808080), function = Color(0xFFFFC66D), type = Color(0xFF4EADE5),
            )
        } else {
            CodeColors(
                keyword = Color(0xFF0033B3), string = Color(0xFF067D17), number = Color(0xFF1750EB),
                comment = Color(0xFF8C8C8C), function = Color(0xFF00627A), type = Color(0xFF7A3E9D),
            )
        }
    }
}

/**
 * Editable code view with line numbers and syntax colouring (Kotlin, Dart, JS).
 * Long lines soft-wrap; the gutter numbers only the first visual row of each
 * source line so numbers stay aligned. (A horizontalScroll around the text
 * field breaks tap-to-place-cursor on iOS, so wrapping is used instead.)
 */
@Composable
fun CodeEditor(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    syntax: Syntax = Syntax.Kotlin,
    readOnly: Boolean = false,
) {
    val colors = rememberCodeColors()
    val transformation = remember(colors, syntax) { CodeVisualTransformation(colors, syntax) }
    val textStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = MaterialTheme.colorScheme.onSurface,
    )
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val gutter = gutterText(code, layout)

    Row(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
    ) {
        Text(
            gutter,
            style = textStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)),
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 8.dp, end = 12.dp).widthIn(min = 20.dp),
        )
        BasicTextField(
            value = code,
            onValueChange = onCodeChange,
            readOnly = readOnly,
            textStyle = textStyle,
            visualTransformation = transformation,
            onTextLayout = { layout = it },
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Ascii,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 12.dp),
        )
    }
}

/**
 * One gutter row per visual row: the source line number on the row where a
 * line starts, blank on wrapped continuation rows.
 */
internal fun gutterText(code: String, layout: TextLayoutResult?): String {
    if (layout == null || layout.layoutInput.text.text != code) {
        return (1..code.count { it == '\n' } + 1).joinToString("\n")
    }
    var lineNo = 0
    return (0 until layout.lineCount).joinToString("\n") { row ->
        val start = layout.getLineStart(row)
        if (row == 0 || code.getOrNull(start - 1) == '\n') (++lineNo).toString() else ""
    }
}
