package dev.suryo.codility

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * A language the Code tab can show. [altKey] is the folder under
 * composeApp/solutions holding that version; null means the Kotlin source
 * compiled into the app.
 */
enum class CodeLang(val label: String, val altKey: String?, val syntax: Syntax) {
    Kotlin("Kotlin", null, Syntax.Kotlin),
    Dart("Dart", "dart", Syntax.Dart),
    JavaScript("JavaScript", "js", Syntax.JavaScript),
    Compose("Compose", null, Syntax.Kotlin),
    Flutter("Flutter", "flutter", Syntax.Dart),
    React("React", "react", Syntax.JavaScript),
    BigOKotlin("Kotlin", null, Syntax.Kotlin),
    BigODart("Dart", "bigo_dart", Syntax.Dart),
    BigOJs("JavaScript", "bigo_js", Syntax.JavaScript),
    ;

    fun source(id: String): String =
        (if (altKey == null) SOLUTION_SOURCES[id] else ALT_SOURCES[altKey]?.get(id))
            ?: "// No ${label} version of $id yet."

    companion object {
        val ALGORITHM = listOf(Kotlin, Dart, JavaScript)
        val COMPONENT = listOf(Compose, Flutter, React)
        val BIGO = listOf(BigOKotlin, BigODart, BigOJs)
    }
}

enum class Syntax(val keywords: Set<String>) {
    Kotlin(
        setOf(
            "as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in", "interface", "is",
            "null", "object", "package", "return", "super", "this", "throw", "true", "try", "typealias", "val", "var",
            "when", "while", "import", "private", "internal", "public", "override", "data", "enum", "const",
            "until", "downTo", "step", "inline", "tailrec", "lateinit", "by",
        ),
    ),
    Dart(
        setOf(
            "abstract", "as", "assert", "async", "await", "break", "case", "catch", "class", "const", "continue",
            "default", "do", "else", "enum", "extends", "false", "final", "finally", "for", "if", "import", "in",
            "is", "late", "new", "null", "required", "return", "static", "super", "switch", "this", "throw", "true",
            "try", "var", "void", "while", "with", "yield", "int", "double", "bool", "dynamic", "get", "set",
        ),
    ),
    JavaScript(
        setOf(
            "async", "await", "break", "case", "catch", "class", "const", "continue", "default", "delete", "do",
            "else", "export", "extends", "false", "finally", "for", "from", "function", "if", "import", "in",
            "instanceof", "let", "new", "null", "of", "return", "static", "super", "switch", "this", "throw", "true",
            "try", "typeof", "undefined", "var", "void", "while", "yield",
        ),
    ),
}

data class CodeColors(
    val keyword: Color,
    val string: Color,
    val number: Color,
    val comment: Color,
    val function: Color,
    val type: Color,
)

enum class TokenKind { Keyword, String, Number, Comment, Function, Type }

data class Token(val start: Int, val end: Int, val kind: TokenKind)

// Order matters: comments and strings first so keywords inside them are not matched.
private val TOKEN_REGEX = Regex(
    """(?<blockComment>/\*[\s\S]*?(?:\*/|$))""" +
        """|(?<lineComment>//[^\n]*)""" +
        """|(?<string>"(?:\\.|[^"\\\n])*"?|'(?:\\.|[^'\\\n])*'?|`(?:\\.|[^`\\])*`?)""" +
        """|(?<number>\b\d[\d_]*(?:\.\d+)?(?:e\d+)?[LlFf]?\b)""" +
        """|(?<word>\b[A-Za-z_$][A-Za-z0-9_$]*\b)""",
)

/** Lightweight tokenizer, good enough for colouring one solution file. */
fun tokenizeCode(code: String, syntax: Syntax): List<Token> {
    val tokens = mutableListOf<Token>()
    for (m in TOKEN_REGEX.findAll(code)) {
        val r = m.range
        val kind = when {
            m.groups["blockComment"] != null || m.groups["lineComment"] != null -> TokenKind.Comment
            m.groups["string"] != null -> TokenKind.String
            m.groups["number"] != null -> TokenKind.Number
            else -> {
                val word = m.value
                val next = code.drop(r.last + 1).firstOrNull { !it.isWhitespace() }
                when {
                    word in syntax.keywords -> TokenKind.Keyword
                    next == '(' -> TokenKind.Function
                    word.first().isUpperCase() -> TokenKind.Type
                    else -> null
                }
            }
        } ?: continue
        tokens += Token(r.first, r.last + 1, kind)
    }
    return tokens
}

fun tokenizeKotlin(code: String): List<Token> = tokenizeCode(code, Syntax.Kotlin)

fun highlightCode(code: String, syntax: Syntax, colors: CodeColors): AnnotatedString = buildAnnotatedString {
    append(code)
    for (t in tokenizeCode(code, syntax)) {
        val style = when (t.kind) {
            TokenKind.Keyword -> SpanStyle(color = colors.keyword, fontWeight = FontWeight.SemiBold)
            TokenKind.String -> SpanStyle(color = colors.string)
            TokenKind.Number -> SpanStyle(color = colors.number)
            TokenKind.Comment -> SpanStyle(color = colors.comment, fontStyle = FontStyle.Italic)
            TokenKind.Function -> SpanStyle(color = colors.function)
            TokenKind.Type -> SpanStyle(color = colors.type)
        }
        addStyle(style, t.start, t.end)
    }
}

/** Colours text in a text field without changing it, so cursor offsets map 1:1. */
class CodeVisualTransformation(private val colors: CodeColors, private val syntax: Syntax) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(highlightCode(text.text, syntax, colors), OffsetMapping.Identity)
}
