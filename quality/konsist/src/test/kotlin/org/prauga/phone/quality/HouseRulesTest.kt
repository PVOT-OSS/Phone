/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.quality

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

/** The code rules that the compiler, detekt and Lint don't check. Kotlin here is all PVOT code. */
class HouseRulesTest {
    private val scope =
        Konsist.scopeFromProject().slice { file ->
            SKIPPED.none { file.projectPath.removePrefix("/").startsWith(it) }
        }

    @Test
    fun everyFileCarriesALicenceHeader() {
        scope.files.assertTrue { file -> LICENCE.any { it in file.text.take(HEADER_LENGTH) } }
    }

    @Test
    fun codeNeverSpellsOutAFullyQualifiedName() {
        scope.files.assertFalse { file ->
            file.text
                .lineSequence()
                .filterNot { it.startsWith("package ") || it.startsWith("import ") }
                .map(::code)
                .any(QUALIFIED::containsMatchIn)
        }
    }

    @Test
    fun logsGoThroughLogUtil() {
        outsideTheLogger().assertFalse { file -> file.hasImport { it.name == "android.util.Log" } }
    }

    @Test
    fun nothingIsPrintedPastTheLog() {
        outsideTheLogger().assertFalse { file ->
            file.text.lineSequence().map(::code).any(PRINTED::containsMatchIn)
        }
    }

    @Test
    fun viewModelsAreNamedSo() {
        viewModels().assertTrue { it.name.endsWith(VIEW_MODEL) }
    }

    private fun viewModels() =
        scope.classes().filter { cls -> cls.parents().any { it.name in VIEW_MODEL_BASES } }

    private fun outsideTheLogger() = scope.files.filterNot { it.name == LOGGER }

    private companion object {
        const val VIEW_MODEL = "ViewModel"
        const val HEADER_LENGTH = 600
        const val LOGGER = "LogUtil"
        val VIEW_MODEL_BASES = setOf(VIEW_MODEL, "AndroidViewModel")
        val SKIPPED = listOf("PvotLib/", ".claude/", "build-logic/")
        val LICENCE = listOf("SPDX-License-Identifier", "Licensed under the Apache License")
        val PRINTED = Regex("""\bprintln\(|\bprintStackTrace\(|\bSystem\.(out|err)\b""")
        val QUALIFIED =
            Regex(
                """\b(?:org|com|android|androidx|java|javax|kotlinx|dagger)""" +
                    """(?:\.[a-z][a-z0-9_]*)+\.[A-Z]"""
            )

        /** [line] without string literals and comments, which may name types freely. */
        fun code(line: String): String {
            val withoutStrings = line.replace(Regex(""""(?:[^"\\]|\\.)*""""), "\"\"")
            val start = withoutStrings.trimStart()
            return if (start.startsWith("*") || start.startsWith("/*")) ""
            else withoutStrings.substringBefore("//")
        }
    }
}
