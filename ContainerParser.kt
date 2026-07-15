/**
 * ContainerParser.kt
 * * Implementation of a pure structural recursive parser for nested cargo strings.
 * *
 * * JVM Call Stack Operation:
 * 1. Creation: Every time the parser encounters a '[', a new stack frame is pushed
 * onto the JVM stack. This frame encapsulates the current depth and local package list.
 * 2. Execution: The function iterates through the string using a shared cursor.
 * 3. Destruction: Upon hitting ']' or end-of-string, the frame is popped off the stack,
 * freeing memory and returning the collected IDs to the parent caller.
 */

class UnbalancedBracketException(message: String) : Exception(message)

object ContainerParser {

    fun parse(input: String): List<String> {
        return parseRecursive(input, intArrayOf(0), 0)
    }

    private fun parseRecursive(input: String, cursor: IntArray, depth: Int): List<String> {
        val packageIds = mutableListOf<String>()

        while (cursor[0] < input.length) {
            val char = input[cursor[0]]

            when {
                char == '[' -> {
                    cursor[0]++
                    packageIds.addAll(parseRecursive(input, cursor, depth + 1))
                }
                char == ']' -> {
                    if (depth == 0) throw UnbalancedBracketException("Structural Mismatch: Extra closing bracket found.")
                    cursor[0]++
                    return packageIds
                }
                input.startsWith("PKG-", cursor[0]) -> {
                    packageIds.add(extractPackageId(input, cursor))
                }
                else -> cursor[0]++
            }
        }

        if (depth > 0) throw UnbalancedBracketException("Structural Mismatch: Missing closing bracket.")

        return packageIds
    }

    private fun extractPackageId(input: String, cursor: IntArray): String {
        val startPosition = cursor[0]
        while (cursor[0] < input.length &&
            (input[cursor[0]].isLetterOrDigit() || input[cursor[0]] == '-')) {
            cursor[0]++
        }
        return input.substring(startPosition, cursor[0])
    }
}

fun main() {
    // Testing suite covering all requirements:
    val testCases = listOf(
        "Crate [ Box [ PKG-101 ] , PKG-102 ]",
        " Crate [ Box [ PKG-101 ] , PKG-102 ] ",
        "Crate[Box[],PKG-202]",
        "Box[PKG-101,,PKG-102]"
    )

    println("--- Cargo Parsing Test Suite ---")

    for (case in testCases) {
        println("\nParsing: '$case'")
        try {
            val result = ContainerParser.parse(case)
            if (result.isEmpty()) {
                println("Result: No packages found.")
            } else {
                result.forEachIndexed { index, id ->
                    println("${index + 1}. Package ID: $id")
                }
            }
        } catch (e: UnbalancedBracketException) {
            println("Caught Expected Exception: ${e.message}")
        }
    }
    println("\n--------------------------------")
}