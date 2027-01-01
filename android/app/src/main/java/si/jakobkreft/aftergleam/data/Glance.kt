package si.jakobkreft.aftergleam.data

/**
 * The problem, method and result sentences of an abstract, picked by rules and shown verbatim.
 *
 * A shortened Kotlin port of `server/paperscroll/glance.py` from PaperScroll,
 * MIT License, Copyright (c) 2026 Kunyu Yang.
 */
object Glance {
    private fun rule(pattern: String, weight: Int) = Regex(pattern, RegexOption.IGNORE_CASE) to weight

    private val method = listOf(
        rule("""\bwe (?:propose|introduce|present|develop|design|devise|construct|build|formulate|release)\b""", 5),
        rule("""\b(?:this|our) (?:paper|work|study) (?:proposes|introduces|presents|develops)""", 6),
        rule("""\bour (?:method|approach|framework|model|system|key idea)\b""", 2),
        rule("""\bwe (?:show|study|investigate|explore|analy[sz]e|leverage|train|use)\b""", 1),
    )
    private val result = listOf(
        rule("""\b(?:outperform\w*|surpass\w*|exceed\w*)""", 4),
        rule("""\bstate[- ]of[- ]the[- ]art\b""", 3),
        rule("""\d+(?:\.\d+)?\s?(?:%|×|x\b|-fold)""", 3),
        rule("""\b(?:achiev|improv|reduc|boost|accelerat)\w*""", 2),
        rule("""\b(?:experiments?|results?|evaluations?)\b.{0,40}\b(?:show|demonstrate|reveal|indicate|confirm)""", 3),
    )
    private val problem = listOf(
        rule("""\b(?:however|yet|but|nevertheless|despite|although|while)\b""", 3),
        rule("""\bremains?\b.{0,40}\b(?:challeng\w*|open|unclear|difficult|limited)""", 4),
        rule("""\b(?:challeng\w*|limitation\w*|limited|struggle\w*|fail\w*|lack\w*|costly|expensive|bottleneck\w*)\b""", 2),
    )

    private val split = Regex("""(?<=[.!?])\s+(?=[A-Z0-9("'\[])""")
    private val abbreviation = Regex("""\b(?:e\.g|i\.e|et al|vs|cf|Fig|Eq|Sec|approx|resp|No|etc)\.$""")

    fun sentences(text: String): List<String> {
        val out = mutableListOf<String>()
        for (part in text.trim().split(split)) {
            if (out.isNotEmpty() && (abbreviation.containsMatchIn(out.last()) || out.last().length < 25)) {
                out[out.lastIndex] = out.last() + " " + part
            } else {
                out.add(part)
            }
        }
        return out.filter { it.isNotBlank() }
    }

    data class Line(val label: String, val text: String)

    /** Up to three lines in the abstract's order of reasoning; no sentence is used twice. */
    fun of(abstract: String): List<Line> {
        val all = sentences(abstract)
        val used = mutableSetOf<Int>()
        fun pick(rules: List<Pair<Regex, Int>>): String? {
            val best = all.indices.filter { it !in used }
                .map { i -> i to rules.sumOf { (re, w) -> if (re.containsMatchIn(all[i])) w else 0 } }
                .filter { it.second >= 2 }
                .maxByOrNull { it.second } ?: return null
            used.add(best.first)
            return all[best.first]
        }
        val m = pick(method)
        val r = pick(result)
        val p = pick(problem)
        return listOfNotNull(
            p?.let { Line("Problem", it) },
            m?.let { Line("Method", it) },
            r?.let { Line("Result", it) },
        )
    }
}
