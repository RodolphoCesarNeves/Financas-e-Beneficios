package br.com.rodolpho.financasebeneficios.domain

data class CardBenefit(
    val name: String,
    val brand: String,
    val category: String,
    val description: String,
    val eligibility: String,
    val sourceName: String,
    val sourceUrl: String,
    val checkedOn: String,
    val tier: String? = null
)

object BenefitCatalog {
    private const val CHECKED_ON = "15/12/2026"

    private val entries = listOf(
        CardBenefit(
            "Visa Airport Companion", "Visa", "Viagem",
            "Programa de experiências em aeroportos, com salas VIP, ofertas e serviços.",
            "Visa Infinite, Signature e Platinum; disponibilidade e acessos dependem das regras do programa e do emissor.",
            "Visa Brasil", "https://www.visa.com.br/pay-with-visa/cards/beneficios.html", CHECKED_ON
        ),
        CardBenefit(
            "Visa Infinite Lounge", "Visa", "Viagem",
            "Sala VIP Visa no Terminal 3 do Aeroporto de Guarulhos, conforme condições oficiais.",
            "Visa Infinite e variantes empresariais elegíveis; consulte regras de acesso.",
            "Visa Brasil", "https://www.visa.com.br/pay-with-visa/cards/beneficios.html", CHECKED_ON
        ),
        CardBenefit(
            "Visa Infinite Fast Pass", "Visa", "Viagem",
            "Serviço de embarque prioritário em aeroportos participantes.",
            "Visa Infinite; locais, disponibilidade e condições devem ser confirmados na página oficial.",
            "Visa Brasil", "https://www.visa.com.br/pay-with-visa/cards/beneficios.html", CHECKED_ON
        ),
        CardBenefit(
            "Seguro Emergência Médica Internacional", "Visa", "Seguro",
            "Cobertura de emergência médica em viagem, sujeita a emissão de certificado e termos do seguro.",
            "Variantes Visa elegíveis; pagamento da passagem e emissão do bilhete podem ser exigidos.",
            "Visa Brasil", "https://www.visa.com.br/pay-with-visa/cards/beneficios.html", CHECKED_ON
        ),
        CardBenefit(
            "Visa Concierge", "Visa", "Assistência",
            "Serviço de assistência para solicitações como reservas e organização de experiências.",
            "Benefício associado a variantes elegíveis; confirme disponibilidade para o cartão e país.",
            "Visa Brasil", "https://www.visa.com.br/pay-with-visa/cards/beneficios.html", CHECKED_ON
        ),
        CardBenefit(
            "Concierge Mastercard Black", "Mastercard", "Assistência",
            "Serviço de concierge descrito no Guia de Benefícios Mastercard Black.",
            "Portadores de Mastercard Black elegível; consulte a versão vigente do guia e o emissor.",
            "Guia de Benefícios Mastercard Black", "https://mastercard.com.br/content/dam/mccom/pt-br/Consumers/features-benefits/guia-de-beneficios/cartoes-de-credito-de-consumidor/Guia_de_Beneficios-Black%20Brasil.pdf", CHECKED_ON
        ),
        CardBenefit(
            "MasterAssist Black", "Mastercard", "Seguro",
            "Assistência médica em viagens, com coberturas, limites e exclusões definidos no guia.",
            "Mastercard Black elegível; bilhete de seguro e condições contratuais podem ser necessários.",
            "Guia de Benefícios Mastercard Black", "https://mastercard.com.br/content/dam/mccom/pt-br/Consumers/features-benefits/guia-de-beneficios/cartoes-de-credito-de-consumidor/Guia_de_Beneficios-Black%20Brasil.pdf", CHECKED_ON
        ),
        CardBenefit(
            "Proteção de bagagem e inconveniências de viagem", "Mastercard", "Viagem",
            "O guia Black descreve benefícios relacionados a bagagem e inconveniências de viagem.",
            "Mastercard Black elegível; consulte cobertura, emissão do bilhete e exclusões atuais.",
            "Guia de Benefícios Mastercard Black", "https://mastercard.com.br/content/dam/mccom/pt-br/Consumers/features-benefits/guia-de-beneficios/cartoes-de-credito-de-consumidor/Guia_de_Beneficios-Black%20Brasil.pdf", CHECKED_ON
        ),
        CardBenefit(
            "Benefícios personalizáveis Elo Nanquim", "Elo", "Experiências",
            "A Elo informa opções de benefícios que o titular pode escolher para personalizar o cartão.",
            "Elo Nanquim; quantidade, catálogo e ativação dependem do cartão e do emissor.",
            "Elo Brasil", "https://www.elo.com.br/cartoes/elo-nanquim/", CHECKED_ON
        ),
        CardBenefit(
            "Sala VIP Priority Pass", "Elo", "Viagem",
            "Benefício de acesso a salas VIP descrito nos termos oficiais Elo.",
            "Elegibilidade, quantidade de acessos gratuitos e cobrança variam conforme a variante e o regulamento.",
            "Termos e Condições Sala VIP Elo", "https://termos-e-regulamentos.elo.com.br/Termos_e_Condicoes_Sala_Vip.pdf", CHECKED_ON
        ),
        CardBenefit(
            "Ofertas e descontos Elo", "Elo", "Ofertas",
            "Portal de ofertas com campanhas em parceiros de diferentes categorias.",
            "As campanhas podem ser limitadas por emissor, variante, modalidade de pagamento, período e estoque.",
            "Ofertas Elo", "https://www.elo.com.br/ofertas/", CHECKED_ON
        )
    )

    fun all(): List<CardBenefit> = entries.toList()

    fun brands(): List<String> = entries.map { it.brand }.distinct().sorted()

    fun categories(): List<String> = entries.map { it.category }.distinct().sorted()

    fun tiers(): List<String> = entries.mapNotNull { it.tier }.flatMap { it.split(",").map(String::trim) }.distinct().sorted()

    fun filter(query: String = "", brand: String? = null, category: String? = null, tier: String? = null): List<CardBenefit> {
        val term = query.trim().lowercase()
        return entries.filter { benefit ->
            val matchesQuery = term.isBlank() || listOf(
                benefit.name, benefit.brand, benefit.category, benefit.description, benefit.eligibility
            ).any { it.lowercase().contains(term) }
            val matchesBrand = brand.isNullOrBlank() || benefit.brand.equals(brand, ignoreCase = true)
            val matchesCategory = category.isNullOrBlank() || benefit.category.equals(category, ignoreCase = true)
            val matchesTier = tier.isNullOrBlank() || benefit.tier.orEmpty().split(",").any { it.trim().equals(tier, ignoreCase = true) }
            matchesQuery && matchesBrand && matchesCategory && matchesTier
        }.sortedWith(compareBy<CardBenefit> { it.brand }.thenBy { it.category }.thenBy { it.name })
    }
}
