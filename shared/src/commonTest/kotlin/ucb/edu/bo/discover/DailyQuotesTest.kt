package ucb.edu.bo.discover

import ucb.edu.bo.discover.presentation.localQuotes
import ucb.edu.bo.discover.presentation.quoteForDay
import kotlin.test.Test
import kotlin.test.assertEquals

class DailyQuotesTest {

    @Test
    fun eachDayOfTheCycleShowsADifferentQuote() {
        val shown = (1..localQuotes.size).map { quoteForDay(it) }

        assertEquals(localQuotes, shown)
    }

    @Test
    fun theListStartsAgainAfterTheLastQuote() {
        assertEquals(quoteForDay(1), quoteForDay(localQuotes.size + 1))
        assertEquals(localQuotes[(366 - 1) % localQuotes.size], quoteForDay(366))
    }
}
