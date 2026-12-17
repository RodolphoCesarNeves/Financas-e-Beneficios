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

    private val expandedEntries = listOf(
        CardBenefit("Seguro Atraso de Bagagem", "Visa", "Seguro", "Assistência financeira para despesas urgentes enquanto aguarda bagagem atrasada; exige bilhete e termos aplicáveis.", "Visa Infinite e Signature; confirmar emissor, pagamento da passagem e emissão prévia do bilhete.", "Visa Brasil", "https://www.visa.com.br/pt_br/visa-ofertas-e-promocoes/cobertura-de-atraso-de-bagagem-ampliada/141814?category=134%2C135", "16/12/2026", "Infinite, Signature"),
        CardBenefit("Seguro Perda ou Roubo de Bagagem", "Visa", "Seguro", "Cobertura de viagem sujeita a limites, documentos e exclusões do seguro.", "Variantes Visa elegíveis; consultar portal de benefícios e bilhete emitido.", "Visa Brasil", "https://www.visa.com.br/pague-com-visa/cartoes/beneficios.html", "16/12/2026", "Infinite, Signature"),
        CardBenefit("Seguro Atraso de Embarque", "Visa", "Seguro", "Proteção para atraso de embarque, sujeita a condições e limites contratuais.", "Variantes Visa elegíveis conforme emissor e bilhete de seguro.", "Visa Brasil", "https://www.visa.com.br/pague-com-visa/cartoes/beneficios.html", "16/12/2026", "Infinite, Signature"),
        CardBenefit("Seguro Cancelamento de Viagem", "Visa", "Seguro", "Proteção para cancelamento de viagem, conforme evento coberto, limites e exclusões.", "Variantes Visa elegíveis; consultar portal de benefícios e bilhete emitido.", "Visa Brasil", "https://www.visa.com.br/pague-com-visa/cartoes/beneficios.html", "16/12/2026", "Infinite, Signature"),
        CardBenefit("Seguro Veículos de Locadora", "Visa", "Seguro", "Cobertura para veículos alugados, conforme termos e pagamento elegível.", "Variantes Visa elegíveis; consultar termos e condições atualizados.", "Visa Brasil", "https://www.visa.com.br/pague-com-visa/cartoes/beneficios.html", "16/12/2026", "Infinite, Signature"),
        CardBenefit("Proteção de Compras", "Visa", "Proteção de compras", "Proteção de compras elegíveis contra eventos cobertos, conforme limites e exclusões.", "Variantes participantes; confirmar benefício do cartão e emissão de certificado quando exigida.", "Visa Brasil", "https://www.visa.com.br/suporte-visa/consumer/seguros-e-servicos-de-assistencia.html", "16/12/2026", "Infinite, Signature, Platinum"),
        CardBenefit("Visa Luxury Hotel Collection", "Visa", "Viagem", "Programa de benefícios em hotéis participantes, com condições específicas por propriedade.", "Cartões e reservas elegíveis; consultar disponibilidade e termos.", "Visa Brasil", "https://www.visa.com.br/pague-com-visa/cartoes/beneficios.html", "16/12/2026", "Infinite"),
        CardBenefit("Mastercard Airport Experiences", "Mastercard", "Viagem", "Programa de experiências e acesso a salas VIP conforme elegibilidade do cartão e do programa.", "Mastercard Black elegível; regras de acesso, cobrança e cadastro podem variar.", "Mastercard Brasil", "https://www.mastercard.com.br/pt-br/personal/find-a-card/credit-card/black-credit-card.html", "16/12/2026", "Black"),
        CardBenefit("Proteção contra Atraso de Viagem", "Mastercard", "Viagem", "Benefício de inconveniência de viagem descrito no guia Black, sujeito a critérios e comprovação.", "Mastercard Black elegível; confirmar versão vigente do guia e condições do seguro.", "Guia Mastercard Black", "https://mastercard.com.br/content/dam/mccom/pt-br/Consumers/features-benefits/guia-de-beneficios/cartoes-de-credito-de-consumidor/Guia_de_Beneficios-Black%20Brasil.pdf", "16/12/2026", "Black"),
        CardBenefit("Proteção de Bagagem Mastercard", "Mastercard", "Seguro", "Cobertura para eventos cobertos relacionados à bagagem, conforme guia e documentação exigida.", "Mastercard Black elegível; bilhete, pagamento e limites aplicáveis.", "Guia Mastercard Black", "https://mastercard.com.br/content/dam/mccom/pt-br/Consumers/features-benefits/guia-de-beneficios/cartoes-de-credito-de-consumidor/Guia_de_Beneficios-Black%20Brasil.pdf", "16/12/2026", "Black"),
        CardBenefit("Seguro Garantia Estendida", "Elo", "Proteção de compras", "Ampliação da garantia original para produtos elegíveis, conforme termos e limites.", "Cartões Elo participantes; consultar emissor e regras do benefício.", "Elo Brasil", "https://www.elo.com.br/mais-com-elo/", "16/12/2026", "Grafite, Nanquim, Diners Club"),
        CardBenefit("Seguro Proteção de Compras Elo", "Elo", "Proteção de compras", "Proteção de produtos elegíveis em caso de dano, roubo ou furto, conforme regulamento.", "Cartões Elo participantes; consultar emissor e condições.", "Elo Brasil", "https://www.elo.com.br/mais-com-elo/", "16/12/2026", "Grafite, Nanquim, Diners Club"),
        CardBenefit("Transfer Aeroporto", "Elo", "Viagem", "Serviço de transporte para deslocamentos de ou para aeroportos, sujeito a disponibilidade e regras.", "Variantes elegíveis e emissores participantes; verificar disponibilidade no Elo Flex.", "Elo Brasil", "https://www.elo.com.br/mais-com-elo/", "16/12/2026", "Nanquim, Diners Club"),
        CardBenefit("Deslocamento para Viagem", "Elo", "Viagem", "Transporte de ida e volta para rodoviárias e aeroportos em viagens, conforme condições do benefício.", "Benefício divulgado para variantes elegíveis, inclusive Elo Grafite; confirmar emissor.", "Elo Brasil", "https://www.elo.com.br/mais-com-elo/", "16/12/2026", "Grafite"),
        CardBenefit("Seguro Viagem Elo", "Elo", "Seguro", "Cobertura de viagem conforme regulamento, limites e condições do emissor.", "Variantes Elo elegíveis; consultar certificado e emissor.", "Elo Brasil", "https://www.elo.com.br/mais-com-elo/", "16/12/2026", "Nanquim, Diners Club"),
        CardBenefit("Sala VIP Priority Pass Elo", "Elo", "Viagem", "Acessos Priority Pass conforme variante e termos vigentes; franquias não são universais.", "Termos Elo consultados indicam franquias diferentes por variante; confirmar emissor e regulamento.", "Termos Sala VIP Elo", "https://termos-e-regulamentos.elo.com.br/Termos_e_Condicoes_Sala_Vip.pdf", "16/12/2026", "Nanquim, Diners Club")
    )

    fun all(): List<CardBenefit> = entries + expandedEntries

    fun brands(): List<String> = all().map { it.brand }.distinct().sorted()

    fun categories(): List<String> = all().map { it.category }.distinct().sorted()

    fun tiers(): List<String> = all().flatMap { benefit -> benefit.tier?.split(",")?.map(String::trim) ?: listOf("Infinite", "Signature", "Platinum", "Black", "Nanquim", "Grafite", "Diners Club").filter { benefit.eligibility.contains(it, ignoreCase = true) } }.distinct().sorted()

    fun filter(query: String = "", brand: String? = null, category: String? = null, tier: String? = null): List<CardBenefit> {
        val term = query.trim().lowercase()
        return all().filter { benefit ->
            val matchesQuery = term.isBlank() || listOf(
                benefit.name, benefit.brand, benefit.category, benefit.description, benefit.eligibility
            ).any { it.lowercase().contains(term) }
            val matchesBrand = brand.isNullOrBlank() || benefit.brand.equals(brand, ignoreCase = true)
            val matchesCategory = category.isNullOrBlank() || benefit.category.equals(category, ignoreCase = true)
            val eligibleTiers = benefit.tier?.split(",") ?: listOf("Infinite", "Signature", "Platinum", "Black", "Nanquim", "Grafite", "Diners Club").filter { benefit.eligibility.contains(it, ignoreCase = true) }
            val matchesTier = tier.isNullOrBlank() || eligibleTiers.any { it.trim().equals(tier, ignoreCase = true) }
            matchesQuery && matchesBrand && matchesCategory && matchesTier
        }.sortedWith(compareBy<CardBenefit> { it.brand }.thenBy { it.category }.thenBy { it.name })
    }
}
