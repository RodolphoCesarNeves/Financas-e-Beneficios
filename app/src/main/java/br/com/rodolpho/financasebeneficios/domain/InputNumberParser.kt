package br.com.rodolpho.financasebeneficios.domain

/**
 * Converte entradas numéricas comuns em pt-BR e en-US para Double.
 * Exemplos: 1.234,56; 1234,56; 1,234.56; 1234.56.
 * Quando há apenas ponto e exatamente três dígitos à direita, assume agrupamento de milhar.
 */
object InputNumberParser {
    fun parse(raw: String): Double {
        val cleaned = raw.trim()
            .replace("R$", "", ignoreCase = true)
            .replace("\u00a0", "")
            .replace(" ", "")
        require(cleaned.isNotEmpty()) { "Informe um valor numérico." }
        require(cleaned.matches(Regex("[+-]?[0-9.,]+"))) { "Valor numérico inválido." }

        val normalized = when {
            cleaned.contains(',') && cleaned.contains('.') -> {
                if (cleaned.lastIndexOf(',') > cleaned.lastIndexOf('.')) {
                    cleaned.replace(".", "").replace(',', '.')
                } else {
                    cleaned.replace(",", "")
                }
            }
            cleaned.contains(',') -> cleaned.replace(',', '.')
            cleaned.contains('.') -> {
                val parts = cleaned.split('.')
                if (parts.size > 2) {
                    require(parts.drop(1).all { it.length == 3 }) { "Separadores numéricos inválidos." }
                    parts.joinToString("")
                } else if (parts[1].length == 3 && parts[0].removePrefix("+").removePrefix("-").length in 1..3) {
                    parts.joinToString("")
                } else {
                    cleaned
                }
            }
            else -> cleaned
        }

        require(normalized.matches(Regex("[+-]?[0-9]+(\\.[0-9]+)?"))) {
            "Valor numérico inválido."
        }
        return normalized.toDouble().also {
            require(it.isFinite()) { "Valor numérico fora do limite permitido." }
        }
    }
}
