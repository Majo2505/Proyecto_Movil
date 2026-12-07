package ucb.edu.bo.discover.presentation

import org.jetbrains.compose.resources.StringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.discover_quote_01_author
import proyecto.shared.generated.resources.discover_quote_01_text
import proyecto.shared.generated.resources.discover_quote_02_author
import proyecto.shared.generated.resources.discover_quote_02_text
import proyecto.shared.generated.resources.discover_quote_03_author
import proyecto.shared.generated.resources.discover_quote_03_text
import proyecto.shared.generated.resources.discover_quote_04_author
import proyecto.shared.generated.resources.discover_quote_04_text
import proyecto.shared.generated.resources.discover_quote_05_author
import proyecto.shared.generated.resources.discover_quote_05_text
import proyecto.shared.generated.resources.discover_quote_06_author
import proyecto.shared.generated.resources.discover_quote_06_text
import proyecto.shared.generated.resources.discover_quote_07_author
import proyecto.shared.generated.resources.discover_quote_07_text
import proyecto.shared.generated.resources.discover_quote_08_author
import proyecto.shared.generated.resources.discover_quote_08_text
import proyecto.shared.generated.resources.discover_quote_09_author
import proyecto.shared.generated.resources.discover_quote_09_text
import proyecto.shared.generated.resources.discover_quote_10_author
import proyecto.shared.generated.resources.discover_quote_10_text
import proyecto.shared.generated.resources.discover_quote_11_author
import proyecto.shared.generated.resources.discover_quote_11_text
import proyecto.shared.generated.resources.discover_quote_12_author
import proyecto.shared.generated.resources.discover_quote_12_text
import proyecto.shared.generated.resources.discover_quote_13_author
import proyecto.shared.generated.resources.discover_quote_13_text
import proyecto.shared.generated.resources.discover_quote_14_author
import proyecto.shared.generated.resources.discover_quote_14_text
import proyecto.shared.generated.resources.discover_quote_15_author
import proyecto.shared.generated.resources.discover_quote_15_text

internal data class LocalQuote(val text: StringResource, val author: StringResource)

internal val localQuotes = listOf(
    LocalQuote(Res.string.discover_quote_01_text, Res.string.discover_quote_01_author),
    LocalQuote(Res.string.discover_quote_02_text, Res.string.discover_quote_02_author),
    LocalQuote(Res.string.discover_quote_03_text, Res.string.discover_quote_03_author),
    LocalQuote(Res.string.discover_quote_04_text, Res.string.discover_quote_04_author),
    LocalQuote(Res.string.discover_quote_05_text, Res.string.discover_quote_05_author),
    LocalQuote(Res.string.discover_quote_06_text, Res.string.discover_quote_06_author),
    LocalQuote(Res.string.discover_quote_07_text, Res.string.discover_quote_07_author),
    LocalQuote(Res.string.discover_quote_08_text, Res.string.discover_quote_08_author),
    LocalQuote(Res.string.discover_quote_09_text, Res.string.discover_quote_09_author),
    LocalQuote(Res.string.discover_quote_10_text, Res.string.discover_quote_10_author),
    LocalQuote(Res.string.discover_quote_11_text, Res.string.discover_quote_11_author),
    LocalQuote(Res.string.discover_quote_12_text, Res.string.discover_quote_12_author),
    LocalQuote(Res.string.discover_quote_13_text, Res.string.discover_quote_13_author),
    LocalQuote(Res.string.discover_quote_14_text, Res.string.discover_quote_14_author),
    LocalQuote(Res.string.discover_quote_15_text, Res.string.discover_quote_15_author),
)

internal fun quoteForDay(dayOfYear: Int): LocalQuote = localQuotes[(dayOfYear - 1).mod(localQuotes.size)]
