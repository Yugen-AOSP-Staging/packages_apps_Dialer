/*
 * SPDX-FileCopyrightText: 2023-2026 Andrew Gunnerson
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.bcr.template


class Template(template: String) {
    companion object {
        private fun escape(input: String): String =
            input.replace("([\\\\{}\\[\\]|])".toRegex(), "\\\\$1")

        /**
         * Find the first instance of a variable reference for {name} and return every literal
         * prefix that can possibly be used to find it.
         */
        internal fun findVariableRefInternal(
            template: TemplateString,
            name: String,
        ): Pair<VariableRef?, Set<Prefix>> {
            val prefixes = hashSetOf(Prefix("", true))

            for (clause in template.clauses) {
                when (clause) {
                    is StringLiteral -> {
                        val newPrefixes = prefixes.map {
                            it.copy(literal = it.literal + clause.value)
                        }
                        prefixes.clear()
                        prefixes.addAll(newPrefixes)
                    }
                    is VariableRef -> {
                        if (clause.name == name) {
                            return Pair(clause, prefixes)
                        } else {
                            prefixes.clear()
                            prefixes.add(Prefix("", false))
                        }
                    }
                    is Fallback -> {
                        val newPrefixes = hashSetOf<Prefix>()
                        var haveLiteralChoice = false

                        for (choice in clause.choices) {
                            if (haveLiteralChoice) {
                                break
                            }

                            val (varRef, choicePrefixes) = findVariableRefInternal(choice, name)
                            if (varRef != null) {
                                // Variable found in this fallback choice.
                                return Pair(varRef, choicePrefixes)
                            } else {
                                // Variable not found in this fallback choice, but it may contain
                                // prefixes for further clauses.

                                if (choicePrefixes.any { it.atStart }) {
                                    // This fallback clause is a complete string literal. Any
                                    // further string literal choices (eg. `b` in `[a|b]`) should be
                                    // ignored as they would never be evaluated anyway. This also
                                    // helps mitigate an explosion in prefix possibilities (eg.
                                    // `[a|b][c|d][e|f]{var}`).
                                    haveLiteralChoice = true
                                }

                                for (prefix in choicePrefixes) {
                                    if (prefix.atStart) {
                                        // The subtemplate consists entirely of a string literal.
                                        // Extend our current set of prefixes.
                                        for (oldPrefix in prefixes) {
                                            newPrefixes.add(oldPrefix.copy(
                                                literal = oldPrefix.literal + prefix.literal,
                                            ))
                                        }
                                    } else {
                                        // The fallback choice ends in a string literal. It can only
                                        // serve as a new prefix for later clauses.
                                        newPrefixes.add(prefix)
                                    }
                                }
                            }
                        }

                        prefixes.clear()
                        prefixes.addAll(newPrefixes)
                    }
                }
            }

            return Pair(null, prefixes)
        }
    }

    /** Base type for AST nodes. */
    sealed interface AstNode {
        fun toTemplate(): String
    }

    /** Base type for string clauses. */
    sealed interface Clause : AstNode

    /**
     * AST node representing a literal string with embedded special characters already
     * unescaped.
     */
    data class StringLiteral(val value: String) : Clause {
        override fun toTemplate(): String = escape(value)
    }

    /** AST node representing a variable reference. */
    data class VariableRef(val name: String, val arg: String?) : Clause {
        override fun toTemplate(): String = buildString {
            append('{')
            append(name)
            if (arg != null) {
                append(':')
                append(escape(arg))
            }
            append('}')
        }
    }

    /**
     * AST node representing a fallback clause. This does not include the implicit final empty
     * string choice.
     */
    data class Fallback(val choices: List<TemplateString>) : Clause {
        override fun toTemplate(): String = buildString {
            append('[')
            for ((i, choice) in choices.withIndex()) {
                if (i > 0) {
                    append('|')
                }
                append(choice.toTemplate())
            }
            append(']')
        }
    }

    /**
     * AST node representing a complete string template, which can include string literals,
     * variable references, and fallback clauses.
     */
    data class TemplateString(val clauses: List<Clause>) : AstNode {
        override fun toTemplate(): String = buildString {
            for (clause in clauses) {
                append(clause.toTemplate())
            }
        }
    }

    sealed interface EvalResult {
        data class Success(val value: String) : EvalResult
        data class MissingVariable(var name: String) : EvalResult
    }

    class MissingVariableException(val name: String, cause: Throwable? = null)
        : Exception("Unknown variable: $name", cause)

    val ast: TemplateString = TemplateParser(template).parse()

    override fun toString(): String = ast.toTemplate()

    fun evaluate(getVar: (String, String?) -> String?): String {
        val varCache = hashMapOf<Pair<String, String?>, String?>()
        val getVarCached = { name: String, arg: String? ->
            varCache.getOrPut(Pair(name, arg)) {
                getVar(name, arg)
            }
        }

        fun recurse(node: AstNode): EvalResult {
            when (node) {
                is StringLiteral -> return EvalResult.Success(node.value)
                is VariableRef -> {
                    val value = getVarCached(node.name, node.arg)
                    return if (value != null) {
                        EvalResult.Success(value)
                    } else {
                        EvalResult.MissingVariable(node.name)
                    }
                }
                is Fallback -> {
                    lateinit var lastResult: EvalResult

                    for (choice in node.choices) {
                        lastResult = recurse(choice)

                        when (lastResult) {
                            is EvalResult.Success -> return lastResult
                            is EvalResult.MissingVariable -> continue
                        }
                    }

                    // Return last error
                    return lastResult
                }
                is TemplateString -> {
                    return EvalResult.Success(buildString {
                        for (clause in node.clauses) {
                            when (val result = recurse(clause)) {
                                is EvalResult.Success -> append(result.value)
                                is EvalResult.MissingVariable -> return result
                            }
                        }
                    })
                }
            }
        }

        when (val result = recurse(ast)) {
            is EvalResult.Success -> return result.value
            is EvalResult.MissingVariable -> throw MissingVariableException(result.name)
        }
    }

    internal data class Prefix(
        val literal: String,
        val atStart: Boolean,
    )

    sealed interface VariableRefLocation {
        /**
         * The location of the variable reference is after a string literal. If [atStart] is true,
         * then the literal exists at the very start of the template.
         */
        data class AfterPrefix(val literal: String, val atStart: Boolean) : VariableRefLocation

        /** The location of the variable reference is arbitrary (dependent on other variables). */
        data object Arbitrary : VariableRefLocation
    }

    /**
     * Find the first reference to the specified variable and the set of string literal prefixes
     * that can be used to potentially find it inside a string produced by the template.
     *
     * @param unique Whether to only return a result if there is a single occurrence of the variable
     * reference
     *
     * @return the variable name, argument, and the locations where its value could start in a
     * output string.
     */
    fun findVariableRef(
        name: String,
        unique: Boolean,
    ): Pair<VariableRef, Set<VariableRefLocation>>? {
        val (varRef, prefixes) = findVariableRefInternal(ast, name)
        if (varRef == null) {
            return null
        }

        if (unique && findAllVariableRefs().count { it.name == name } > 1) {
            return null
        }

        val locations = prefixes
            .asSequence()
            .map {
                if (it.literal.isEmpty() && !it.atStart) {
                    VariableRefLocation.Arbitrary
                } else {
                    VariableRefLocation.AfterPrefix(it.literal, it.atStart)
                }
            }
            .toHashSet()

        return Pair(varRef, locations)
    }

    /**
     * Find every variable reference in the template. This includes ones that may not be evaluated
     * by [evaluate] due to being in later fallback choices.
     */
    fun findAllVariableRefs(): List<VariableRef> {
        val refs = mutableListOf<VariableRef>()

        fun recurse(node: AstNode) {
            when (node) {
                is StringLiteral -> {}
                is VariableRef -> refs.add(node)
                is Fallback -> {
                    for (choice in node.choices) {
                        recurse(choice)
                    }
                }
                is TemplateString -> {
                    for (clause in node.clauses) {
                        recurse(clause)
                    }
                }
            }
        }

        recurse(ast)

        return refs
    }
}
/**
 * Hand-written parser for the filename template language:
 * literals (with `\\` escapes for `\\ { } [ ] |`), `{name}` / `{name:arg}` variable references
 * and `[a|b|c]` fallback groups.
 */
private class TemplateParser(private val input: String) {
    private var pos = 0

    fun parse(): Template.TemplateString {
        val result = parseTemplateString()
        if (pos != input.length) {
            fail("Unexpected '${input[pos]}'")
        }
        return result
    }

    private fun fail(message: String): Nothing =
        throw IllegalArgumentException("$message at position $pos in template")

    private fun isSpecial(c: Char) = c == '{' || c == '}' || c == '[' || c == ']' || c == '|'

    private fun parseTemplateString(): Template.TemplateString {
        val clauses = mutableListOf<Template.Clause>()
        while (pos < input.length) {
            val c = input[pos]
            when {
                c == '{' -> clauses.add(parseVariableRef())
                c == '[' -> clauses.add(parseFallback())
                c == '|' || c == ']' -> break
                c == '}' -> fail("Unexpected '}'")
                else -> clauses.add(Template.StringLiteral(parseLiteral()))
            }
        }
        return Template.TemplateString(clauses)
    }

    /** Parse characters up to the next unescaped special character. May be empty. */
    private fun parseLiteral(): String {
        val sb = StringBuilder()
        while (pos < input.length) {
            val c = input[pos]
            if (c == '\\') {
                if (pos + 1 >= input.length) {
                    fail("Dangling backslash")
                }
                val next = input[pos + 1]
                if (next != '\\' && !isSpecial(next)) {
                    fail("Invalid escape '\\$next'")
                }
                sb.append(next)
                pos += 2
            } else if (isSpecial(c)) {
                break
            } else {
                sb.append(c)
                pos++
            }
        }
        return sb.toString()
    }

    private fun parseVariableRef(): Template.VariableRef {
        pos++ // {
        val start = pos
        if (pos >= input.length || !(input[pos].isLetter() || input[pos] == '_')) {
            fail("Expected variable name")
        }
        while (pos < input.length && (input[pos].isLetterOrDigit() || input[pos] == '_')) {
            pos++
        }
        val name = input.substring(start, pos)
        var arg: String? = null
        if (pos < input.length && input[pos] == ':') {
            pos++
            arg = parseLiteral()
        }
        if (pos >= input.length || input[pos] != '}') {
            fail("Expected '}'")
        }
        pos++
        return Template.VariableRef(name, arg)
    }

    private fun parseFallback(): Template.Fallback {
        pos++ // [
        val choices = mutableListOf<Template.TemplateString>()
        while (true) {
            choices.add(parseTemplateString())
            if (pos >= input.length) {
                fail("Unterminated '['")
            }
            val c = input[pos]
            pos++
            if (c == ']') {
                break
            } else if (c != '|') {
                fail("Unexpected '$c'")
            }
        }
        return Template.Fallback(choices)
    }
}
