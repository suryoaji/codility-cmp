package dev.suryo.codility

/**
 * Turns a reference solution into an interview starter: keeps imports, given
 * code (fake APIs, constants, plain data types, Flutter widget shells) and
 * every signature, but replaces implementation bodies with a TODO. Works on
 * top-level blocks found by bracket depth, so it needs no real parser.
 */
fun starterCode(source: String, lang: CodeLang): String {
    val syntax = lang.syntax
    val out = mutableListOf<String>()
    for (block in topLevelBlocks(source)) {
        val first = block.first()
        val stub = when (syntax) {
            Syntax.Kotlin -> kotlinStub(block)
            Syntax.Dart -> dartStub(block)
            Syntax.JavaScript -> jsStub(block)
        }
        out += stub ?: block.joinToString("\n")
        if (first.startsWith("import ")) continue
    }
    val header = when (syntax) {
        Syntax.Kotlin, Syntax.Dart, Syntax.JavaScript -> "// Your solution. Signatures and given code are kept; bodies are yours."
    }
    return (listOf(header) + out).joinToString("\n\n").replace(Regex("(import [^\n]+)\n\n(?=import )"), "$1\n") + "\n"
}

/**
 * The approach summary: the doc comment above the first declaration you have
 * to write (not above given code such as a fake API), without comment markers.
 */
fun hintFrom(source: String): String {
    val comment = mutableListOf<String>()
    var inBlock = false
    var first: List<String>? = null
    for (line in source.lines()) {
        val t = line.trim()
        when {
            inBlock -> {
                comment += t
                if ("*/" in t) inBlock = false
            }
            t.startsWith("/*") -> {
                comment.clear()
                comment += t
                inBlock = "*/" !in t
            }
            t.startsWith("//") -> comment += t
            t.isEmpty() || t.startsWith("@") -> {}
            line.startsWith(" ") || line.startsWith("\t") -> {}
            else -> {
                if (comment.isNotEmpty()) {
                    if (first == null) first = comment.toList()
                    val given = isGiven(t) || listOf("import ", "const ", "final ", "export const", "val ").any { t.startsWith(it) }
                    if (!given) return clean(comment)
                }
                comment.clear()
            }
        }
    }
    return first?.let(::clean) ?: "No hint available."
}

private fun clean(lines: List<String>): String =
    lines.joinToString(" ") { it.removePrefix("/**").removeSuffix("*/").trimStart('/', '*', ' ') }
        .replace(Regex("\\s+"), " ").trim()

/** Splits source into top-level declarations (comments dropped), by bracket depth. */
internal fun topLevelBlocks(source: String): List<List<String>> {
    val blocks = mutableListOf<List<String>>()
    var current = mutableListOf<String>()
    var depth = 0
    var inDocComment = false
    for (line in source.lines()) {
        val t = line.trim()
        if (depth == 0 && current.isEmpty()) {
            if (inDocComment) {
                if ("*/" in t) inDocComment = false
                continue
            }
            if (t.startsWith("/*")) {
                if ("*/" !in t) inDocComment = true
                continue
            }
            if (t.isEmpty() || t.startsWith("//")) continue
        }
        current += line
        depth += bracketDelta(line)
        val annotationOnly = t.startsWith("@") && depth == 0 // @Composable, @OptIn(...) belong to the next line
        if (depth <= 0 && !annotationOnly && !t.endsWith(",") && !t.endsWith("=") && !t.endsWith("=>")) {
            blocks += current
            current = mutableListOf()
            depth = 0
        }
    }
    if (current.isNotEmpty()) blocks += current
    return blocks
}

private fun bracketDelta(line: String): Int {
    var d = 0
    var quote: Char? = null
    var i = 0
    while (i < line.length) {
        val c = line[i]
        when {
            quote != null && c == '\\' -> i++
            quote != null && c == quote -> quote = null
            quote != null -> {}
            c == '/' && line.getOrNull(i + 1) == '/' -> return d // rest is a comment
            c == '"' || c == '\'' || c == '`' -> quote = c
            c == '{' || c == '(' || c == '[' -> d++
            c == '}' || c == ')' || c == ']' -> d--
        }
        i++
    }
    return d
}

private val DECL_NAME = Regex("""(?:\bfun|\bclass|\binterface|\bobject|\bfunction)\s+(?:<[^>]*>\s*)?([A-Za-z_$][\w$]*)""")
private val CALL_NAME = Regex("""([A-Za-z_$][\w$]*)\s*\(""")

/** Name being declared on this line: `fun x(`, `class X`, `function x(`, or Dart `Type x(`. */
internal fun declaredName(decl: String): String =
    DECL_NAME.find(decl)?.groupValues?.get(1) ?: CALL_NAME.find(decl)?.groupValues?.get(1) ?: decl

/** Given code (fake APIs, exceptions, imports) is shown in full; only the solution is stubbed. */
private fun isGiven(decl: String): Boolean {
    if (decl.startsWith("import ")) return true
    val name = declaredName(decl)
    return "Fake" in name || "Exception" in name
}

/** Lines up to and including the one that opens the body. */
private fun headerOf(block: List<String>): List<String> {
    val idx = block.indexOfFirst { it.trimEnd().endsWith("{") }
    return if (idx >= 0) block.subList(0, idx + 1) else listOf(block.first())
}

private fun kotlinStub(block: List<String>): String? {
    val decl = block.firstOrNull { !it.trim().startsWith("@") }?.trim() ?: return null
    val annotations = block.takeWhile { it.trim().startsWith("@") }
    if (isGiven(decl)) return null
    return when {
        decl.startsWith("fun ") || decl.startsWith("suspend fun ") -> {
            val header = headerOf(block.drop(annotations.size))
            val sig = if (header.last().trimEnd().endsWith("{")) {
                header.joinToString("\n")
            } else {
                // Expression body: keep the signature only.
                decl.substringBefore(" =").trimEnd() + " {"
            }
            (annotations + sig + "    TODO(\"Write your solution\")" + "}").joinToString("\n")
        }
        decl.startsWith("class ") && block.any { it.trim().startsWith("fun ") } ->
            (annotations + headerOf(block.drop(annotations.size)) + "    // TODO: fields and methods" + "}").joinToString("\n")
        else -> null // data types, sealed interfaces, constants: given
    }
}

private val DART_FUNCTION = Regex("""^[A-Za-z_][\w<>?, \[\]()]*\s+\w+\(.*""")

private fun dartStub(block: List<String>): String? {
    val decl = block.first().trim()
    if (isGiven(decl)) return null
    val isClass = decl.startsWith("class ") || decl.startsWith("abstract class ")
    return when {
        isClass && "extends State<" in decl -> listOf(
            block.first(),
            "  // TODO: state fields and handlers",
            "",
            "  @override",
            "  Widget build(BuildContext context) {",
            "    // TODO",
            "    return const Placeholder();",
            "  }",
            "}",
        ).joinToString("\n")
        isClass && ("extends StatefulWidget" in decl || "extends StatelessWidget" in decl) -> null // widget shell: given
        isClass && block.drop(1).any { Regex("""^\s+\S.*\)\s*(async\s*)?\{\s*$""").matches(it) || " get " in it } ->
            (headerOf(block) + "  // TODO: fields and methods" + "}").joinToString("\n")
        isClass -> null
        decl.startsWith("final ") || decl.startsWith("const ") || decl.startsWith("var ") -> null
        DART_FUNCTION.matches(decl) -> {
            val header = headerOf(block)
            val sig = if (header.last().trimEnd().endsWith("{")) header.joinToString("\n") else decl.substringBefore("=>").trimEnd() + " {"
            "$sig\n  // TODO\n  throw UnimplementedError();\n}"
        }
        else -> null
    }
}

private fun jsStub(block: List<String>): String? {
    val decl = block.first().trim()
    if (isGiven(decl)) return null
    return when {
        Regex("""^(export\s+)?(default\s+)?function\s""").containsMatchIn(decl) -> {
            val component = decl.contains("export default function") && decl.firstOrNull { it.isUpperCase() } != null &&
                Regex("""function\s+[A-Z]""").containsMatchIn(decl)
            val body = if (component) "  // TODO\n  return null;" else "  // TODO"
            headerOf(block).joinToString("\n") + "\n" + body + "\n}"
        }
        decl.startsWith("class ") -> headerOf(block).joinToString("\n") + "\n  // TODO: constructor and methods\n}"
        decl.startsWith("export const") && "=>" in decl -> decl.substringBefore("=>").trimEnd() + " => {\n  // TODO\n};"
        else -> null // imports, constants, given fakes
    }
}
