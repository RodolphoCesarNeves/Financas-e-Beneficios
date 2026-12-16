package br.com.rodolpho.financasebeneficios.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class InputNumberParserTest {
    @Test fun parsesBrazilianCurrencyWithThousandsAndDecimals() {
        assertEquals(1234.56, InputNumberParser.parse("R$ 1.234,56"), 0.000001)
        assertEquals(1234.56, InputNumberParser.parse("1234,56"), 0.000001)
    }

    @Test fun parsesDecimalPointWithoutRemovingIt() {
        assertEquals(10000.50, InputNumberParser.parse("10000.50"), 0.000001)
        assertEquals(12.5, InputNumberParser.parse("12.5"), 0.000001)
    }

    @Test fun parsesUsThousandsAndDecimalSeparators() {
        assertEquals(1234.56, InputNumberParser.parse("1,234.56"), 0.000001)
    }

    @Test fun parsesIntegerAndBrazilianThousandsWithoutDecimal() {
        assertEquals(10000.0, InputNumberParser.parse("10000"), 0.000001)
        assertEquals(1234.0, InputNumberParser.parse("1.234"), 0.000001)
    }

    @Test fun rejectsEmptyAndMalformedValues() {
        assertThrows(IllegalArgumentException::class.java) { InputNumberParser.parse("") }
        assertThrows(IllegalArgumentException::class.java) { InputNumberParser.parse("1,2,3") }
        assertThrows(IllegalArgumentException::class.java) { InputNumberParser.parse("abc") }
    }
}
