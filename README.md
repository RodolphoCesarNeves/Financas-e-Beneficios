# Finanças & Benefícios

Aplicativo Android para centralizar a gestão de cartões de crédito, benefícios de bandeiras, oportunidades de renda fixa e simulações de investimentos. O projeto transforma a planilha **Cartões e Investimentos.xlsx** em uma aplicação móvel pesquisável, com cálculos reproduzíveis, dados atualizáveis e funcionamento com cache local.

> **Estado do projeto:** especificação funcional e arquitetura inicial. Este README descreve o escopo planejado a partir das sete abas da planilha e dos requisitos complementares. Não representa funcionalidades já implementadas, nem cotações de mercado vigentes.

## Objetivos

- Reunir em um único aplicativo informações de cartões, anuidade, isenção, pontuação, cashback e salas VIP.
- Comparar produtos de renda fixa por rentabilidade, prazo, carência, liquidez, tributação e risco.
- Simular investimentos com aporte inicial e recorrente, impostos, taxas e inflação.
- Consultar benefícios Visa, Mastercard e Elo por bandeira e categoria.
- Registrar condições pessoais de isenção e acompanhar metas de gasto/investimento.
- Manter as informações atualizáveis sem exigir uma nova versão do APK a cada mudança de catálogo.

## Escopo funcional baseado na planilha

A planilha de origem contém sete abas:

| Aba de origem | Conteúdo identificado | Módulo no aplicativo |
|---|---|---|
| `Cartões` | Cartão, limite, cashback, pontos/vantagens, anuidade, custo, regra de isenção, bandeira, categoria, banco, salas VIP, quantidade de acessos e situação | Catálogo e comparador de cartões |
| `Renda Fixa` | Instituição, tipo, limites mínimo/máximo, taxas por produto, vencimento, carência, IR, IOF, total líquido, rendimento CDI e prazo/liquidez | Ranking de renda fixa |
| `Simulação de investimento em re` | Indicadores macroeconômicos, valor inicial, aportes mensais, duração, modalidades, rentabilidade mensal, valores bruto/líquido, lucro e inflação | Simulador de investimentos |
| `Benefícios Visa` | Categoria elegível, benefício, descrição, detalhes e termos/condições | Catálogo Visa |
| `Benefícios Master` | Categoria elegível, benefício, descrição, detalhes e termos/condições | Catálogo Mastercard |
| `Benefícios Elo` | Categoria elegível, benefício, descrição, detalhes e termos/condições | Catálogo Elo |
| `Isenção Cartões` | Banco, bandeira, categoria, data limite, meta de investimento/gasto, valor realizado e restante | Acompanhamento de isenção |

A aba `Cartões` possui 64 registros preenchidos na versão recebida. A planilha contém dados históricos e exemplos de diferentes emissores; os registros deverão ser importados com sua origem e data de referência, revisados e validados antes de serem apresentados como condições atuais.

## Funcionalidades

### Acompanhamento de isenção de anuidade (implementado)

- Cadastro de metas por cartão e emissor, com critério de gastos ou investimentos.
- Definição do valor exigido, valor realizado, período de apuração e data limite opcional.
- Progresso percentual, valor restante e indicação de meta atingida.
- Atualização do valor realizado e persistência local entre sessões.
- O app não consulta faturas ou saldos automaticamente; os valores são informados pelo usuário e devem seguir as regras do emissor.


### 1. Cartões de crédito

**Catálogo**
- Navegação por banco/emissor, com expansão para os cartões daquele emissor.
- Pesquisa por nome do cartão, emissor, bandeira e categoria.
- Filtros por bandeira (Visa, Mastercard, Elo e outras), categoria (Classic/Standard, Gold, Platinum, Signature, Grafite, Nanquim, Black, Infinite etc.), anuidade, cashback, pontuação e acesso VIP.
- Situação do produto (ativo, bloqueado, cancelado, descontinuado ou a confirmar), separada da disponibilidade comercial atual.
- Inclusão de novos emissores e cartões por atualização do catálogo.

**Ficha do cartão**
- Nome, emissor, bandeira, categoria e modalidade.
- Limite informado, quando aplicável.
- Anuidade: gratuita, cobrada ou condicionada; valor mensal/anual e parcelamento.
- Regras de isenção: gastos mínimos por fatura/mês, investimentos mínimos, portabilidade de salário, relacionamento, negociação ou campanhas.
- Combinação de regras (`OU` / `E`), período de apuração, prazo de validade e observações.
- Cashback, pontos por real/dólar, programa de recompensas, conversão, validade e transferência, quando disponíveis.
- Salas VIP/programas associados (por exemplo, LoungeKey, Priority Pass, Visa Airport Companion e salas próprias), quantidade de acessos gratuitos, titular, adicionais e acompanhantes, custo após franquia e regras de elegibilidade.
- Seguros, assistências, concierge, vantagens e links para regulamentos oficiais.
- Fonte, data de verificação, nível de confiança e histórico de alterações.

**Comparador**
- Comparação lado a lado de anuidade, custo efetivo, regra para isenção, gasto/investimento exigido, pontuação, cashback e acessos VIP.
- Estimativa do custo anual com e sem cumprimento das condições.
- Identificação do cartão mais adequado aos filtros escolhidos, sem declarar um vencedor universal.
- Detalhamento de acompanhantes e acessos por portador, distinguindo política da bandeira e política do emissor.

**Emissores presentes como referência inicial na planilha/requisitos**
C6, Caixa, Banco do Brasil, Inter, Itaú, Nubank, XP, PagBank, Santander, BTG, ModalMais, Original, Pan, Mercado Pago, Méliuz, Next, entre outros. O catálogo deverá poder incluir PicPay, RendimentoPay e novos emissores solicitados. A presença de um nome no catálogo não garante que o produto continue sendo comercializado.

### 2. Ranking de renda fixa

- Lista ordenável por rentabilidade bruta ou líquida estimada.
- Tipos previstos: CDB, RDB, LCI, LCA, LC, debêntures, fundos, Tesouro Direto e outras modalidades suportadas.
- Instituição/emissor, nome da oferta, indexador e taxa (percentual do CDI, percentual do IPCA, taxa prefixada ou outra).
- Aplicação mínima e máxima, vencimento, carência, liquidez e possibilidade de resgate antecipado.
- Tributação aplicável (IR regressivo, IOF quando cabível, isenções e exceções por produto), taxas e custos.
- Valor líquido estimado em um horizonte comparável, com premissas explicitadas.
- Indicador de cobertura do FGC e limites/regras aplicáveis quando o produto e emissor forem elegíveis; não tratar cobertura como garantia de liquidez.
- Filtros por prazo, liquidez, emissor, indexador, risco, aporte mínimo e rentabilidade.
- Identificação de ofertas vencidas, indisponíveis ou sem confirmação, evitando misturá-las a ofertas abertas.
- Registro da data/hora de captura e fonte de cada oferta.

O ranking não deverá ranquear apenas taxas nominais incomparáveis. Produtos com isenção tributária e produtos tributáveis devem ser comparados pelo retorno líquido estimado, respeitando prazo, risco, liquidez e premissas.

### 3. Simulador de investimentos

**Entradas**
- Modalidade: CDB, LCI, LCA, FGTS, fundo de investimento, Tesouro Selic, Tesouro Prefixado, Tesouro IPCA+, Tesouro Direto, fundo DI, poupança e outras opções configuráveis.
- Rentabilidade: percentual do CDI, taxa anual prefixada, índice + spread ou regra específica da modalidade.
- Valor inicial, aporte mensal (inclusive zero) e prazo em meses.
- Taxas de administração, custódia, corretagem ou outras despesas, quando existirem.
- Taxa Selic, CDI, IPCA/inflação acumulada e taxa de referência do Tesouro, com origem e data de atualização.
- Parâmetros específicos do produto, como vencimento e carência.

Para poupança e FGTS, as taxas/regras devem vir preenchidas conforme a regra vigente e ter origem/data indicadas; não devem ser tratadas como um percentual CDI genérico. Taxas macroeconômicas devem ser atualizadas ao abrir a tela e por rotina de atualização, com fallback para o último valor armazenado e aviso quando estiver desatualizado.

**Resultados**
- Rentabilidade mensal equivalente e premissas de conversão de taxas.
- Total aportado (principal inicial + aportes).
- Montante bruto ao final do prazo.
- Impostos, taxas e montante líquido.
- Lucro líquido total, mensal médio, anual médio e diário médio, identificando claramente se são médias ou valores de período.
- Lucro real após inflação, mensal e anual, calculado por retorno real composto (não apenas subtração simples de percentuais quando a precisão exigir composição).
- Comparação de modalidades sob o mesmo cenário e horizonte.
- Gráficos de evolução do capital investido versus rendimento e de rentabilidade anual.
- Tabela mês a mês com saldo, aporte, rendimento, encargos e impostos estimados.

**Regras de cálculo**
- Cálculo por períodos, com datas e convenção de dias úteis/calendário conforme o produto.
- Aportes tratados no início ou fim do período conforme opção explícita; padrão documentado e testado.
- IR calculado sobre o rendimento tributável e conforme prazo aplicável, não sobre o principal.
- IOF aplicado somente quando cabível e de acordo com a tabela/regra vigente.
- Produtos isentos não recebem desconto de IR indevido.
- Fundos podem ter come-cotas e regras particulares; não devem ser calculados como CDB simples.
- Tesouro considera taxa/custódia e condições do título quando conhecidas.
- Arredondamento apenas na apresentação; cálculos internos com precisão decimal adequada.
- Resultados identificados como estimativas, nunca como promessa de rendimento.

### 4. Benefícios das bandeiras

Catálogo separado por bandeira:
- Visa.
- Mastercard.
- Elo.

Cada benefício terá:
- Categorias elegíveis.
- Nome, descrição, detalhes, termos e condições.
- Como utilizar, canais de atendimento, telefones e links.
- Limites, franquias, validade e necessidade de emissão de bilhete/cadastro, quando aplicáveis.
- Fonte oficial, data da última verificação e histórico.

A busca permitirá selecionar bandeira e categoria (por exemplo, Visa Infinite) e listar os benefícios elegíveis. O mesmo benefício poderá atender mais de uma categoria. A aplicação deverá distinguir benefício oferecido pela bandeira daquele concedido exclusivamente pelo emissor.

### 5. Acompanhamento de isenção de anuidade

- Cadastro de cartões mantidos pelo usuário.
- Configuração de uma ou mais metas: gastos, investimentos, portabilidade ou relacionamento.
- Valor exigido, valor realizado, período de apuração, data limite e valor restante.
- Suporte a meta mensal, trimestral, semestral ou anual, conforme a regra.
- Indicador de progresso e alertas próximos ao fechamento/prazo.
- Histórico por cartão e registro da fonte/regra usada.
- Tratamento de regras alternativas (`OU`) e cumulativas (`E`).

A planilha recebida contém uma aba de acompanhamento com banco, bandeira, categoria, data limite, meta, valor realizado e restante. A aplicação expande esse controle para múltiplas metas e períodos.

### 6. Painel inicial

- Resumo dos cartões cadastrados e suas anuidades.
- Progresso das metas de isenção.
- Acessos VIP disponíveis, utilizados e próximos da renovação, quando o emissor/programa informar esses dados.
- Destaques do ranking de renda fixa com data da atualização.
- Atalhos para simulações salvas.
- Indicadores econômicos e estado das fontes.
- Alertas de dados desatualizados e regras com revisão pendente.

### 7. Atualização e qualidade de dados

- Catálogos desacoplados do APK e atualizáveis pelo backend.
- Fontes primárias: páginas, regulamentos, tabelas e APIs oficiais de bancos, emissores, bandeiras, Banco Central, IBGE e Tesouro Nacional, conforme disponibilidade e permissões.
- Cada registro guarda URL/origem, data de coleta, data de vigência, última verificação e status de validação.
- Rotinas agendadas e atualização manual.
- Cache local para consulta offline.
- Detecção de mudanças e trilha de auditoria.
- Revisão humana para alterações importantes ou dados extraídos de páginas sem estrutura estável.
- Sem scraping que viole termos de uso, autenticação ou controles de acesso.
- Alertas de falha de atualização, valores antigos e conflitos entre fontes.

## Fluxos principais

### Fluxo de cartões
1. Usuário abre **Cartões**.
2. Seleciona banco/emissor ou usa pesquisa.
3. O app lista os cartões daquele emissor.
4. Usuário abre a ficha, consulta anuidade, regras, pontos e acessos VIP.
5. Pode comparar cartões, favoritar e cadastrar o cartão para acompanhar isenção.
6. O app exibe fonte e data da última confirmação.

### Fluxo de ranking de renda fixa
1. Usuário abre **Renda Fixa**.
2. Define filtros de modalidade, prazo, liquidez, risco e aporte.
3. O app consulta ofertas atualizadas e o cache local.
4. Normaliza taxas, tributação e custos para comparação.
5. Ordena conforme o critério escolhido e apresenta detalhes e fonte.
6. Usuário envia uma oferta para o simulador, sem contratação automática.

### Fluxo de simulação
1. Usuário escolhe a modalidade.
2. Informa taxa ou percentual de indexador, valor inicial, aportes e prazo.
3. O app atualiza indicadores de referência e mostra a data-base.
4. Motor financeiro calcula evolução, encargos, impostos e inflação.
5. Resultados, gráficos e tabela mensal são exibidos.
6. Usuário salva cenários e compara alternativas.

### Fluxo de benefícios
1. Usuário abre **Benefícios**.
2. Seleciona bandeira e categoria.
3. O app filtra benefícios elegíveis.
4. Usuário abre o detalhe, consulta condições, contatos e link oficial.
5. Pode favoritar ou abrir a página do programa.

### Fluxo de isenção
1. Usuário cadastra o cartão e seleciona a regra aplicável.
2. Informa metas e período de apuração.
3. Registra ou importa gastos/investimentos manualmente (integrações bancárias não são presumidas).
4. O app calcula o restante e apresenta o progresso.
5. Alertas avisam sobre prazo e metas pendentes.

## Arquitetura proposta

### Visão geral

Arquitetura Android nativa, modular, orientada a domínio e com separação entre apresentação, regras de negócio e fontes de dados.

```text
Android (Kotlin + Jetpack Compose)
          |
          v
Presentation / UI (ViewModels, StateFlow)
          |
          v
Domain (Use Cases, Entities, Policies)
          |
          v
Data (Repositories, Mappers, Local/Remote Sources)
       /                         \
      v                           v
Room / DataStore             Retrofit / API
      |                           |
      v                           v
Cache offline              Backend / Fontes externas
                                  |
                                  v
                    Catálogos e indicadores versionados
```

### Tecnologias previstas

| Camada | Tecnologia | Responsabilidade |
|---|---|---|
| Linguagem | Kotlin | Implementação Android |
| Interface | Jetpack Compose + Material 3 | UI declarativa e responsiva |
| Arquitetura | MVVM + Clean Architecture | Separação de responsabilidades |
| Estado | StateFlow / Coroutines | Estado reativo e operações assíncronas |
| Injeção | Hilt | Dependências |
| Persistência | Room | Cache e dados do usuário |
| Preferências | DataStore | Preferências e configurações |
| HTTP | Retrofit + OkHttp | Comunicação com APIs |
| JSON | Kotlin Serialization ou Moshi | Serialização |
| Gráficos | Vico (ou biblioteca equivalente validada) | Séries e comparativos |
| Agendamento | WorkManager | Atualizações periódicas e retentativas |
| Testes | JUnit, MockK, Compose UI Test | Testes unitários e de interface |

### Módulos sugeridos

- `app`: ponto de entrada, navegação e configuração.
- `core:common`: utilitários, tipos monetários, erros e extensões.
- `core:ui`: tema, componentes e design system.
- `core:network`: cliente HTTP, autenticação técnica e tratamento de falhas.
- `core:database`: Room, migrations e DAOs.
- `feature:dashboard`: painel inicial.
- `feature:cards`: catálogo, ficha, busca e comparação.
- `feature:fixedincome`: ofertas, filtros e ranking.
- `feature:simulator`: cenários, motor de cálculo e gráficos.
- `feature:benefits`: catálogos Visa, Mastercard e Elo.
- `feature:feeexemption`: metas e acompanhamento de isenção.
- `domain`: entidades, políticas e casos de uso compartilhados.
- `data`: implementações de repositórios e mapeamentos.
- `backend` (projeto separado): ingestão, validação, versionamento e distribuição de catálogos.

### Modelo de domínio inicial

Entidades principais:
- `Issuer`: instituição emissora.
- `CardProduct`: produto/cartão, bandeira e categoria.
- `AnnualFee`: valor, periodicidade e vigência.
- `ExemptionRule`: critérios, operador lógico, metas e período.
- `RewardProgram`: pontos, cashback e conversão.
- `LoungeAccessPolicy`: programa, franquias, titular, adicional e acompanhante.
- `CardBenefit`: seguros, serviços e vantagens vinculados ao cartão.
- `FixedIncomeOffer`: emissor, produto, indexador, taxa, prazo, carência e liquidez.
- `TaxPolicy`: regra de IR, IOF, isenção e custos com vigência.
- `EconomicIndicator`: indicador, valor, unidade, período e fonte.
- `InvestmentScenario`: parâmetros de simulação e premissas.
- `BenefitProgram` / `BenefitEligibility`: benefício e categorias elegíveis.
- `UserCard` / `ExemptionProgress`: cartões do usuário e evolução de metas.
- `DataSource` / `DataRevision`: fonte, coleta, validade e histórico.

Valores monetários deverão ser armazenados em unidades decimais seguras (por exemplo, centavos ou BigDecimal), nunca em Float/Double para operações financeiras. Taxas terão unidade explícita (percentual, fração, a.a., a.m., % CDI etc.) para evitar ambiguidades.

## Fontes de dados e atualização

Fontes prioritárias a integrar, conforme disponibilidade técnica e termos de uso:
- Banco Central do Brasil: Selic, séries temporais e indicadores disponíveis.
- IBGE: IPCA e demais índices oficiais.
- Tesouro Direto/Tesouro Nacional: dados e características dos títulos.
- Bancos e emissores: páginas oficiais, tabelas de tarifas, regulamentos e contratos dos cartões.
- Visa, Mastercard e Elo: portais de benefícios e regulamentos oficiais.
- Plataformas de investimento: ofertas públicas e condições de aplicação, quando acessíveis.

Não se presume que exista API pública para toda oferta bancária ou regra de cartão. Quando não houver API, a atualização deve usar fonte permitida, revisão e registro explícito de data. O backend deverá marcar como **desatualizado** qualquer dado além da janela de validade definida para sua categoria. O cache não deve apagar a data original da informação.

## Segurança, privacidade e confiabilidade

- Não armazenar credenciais bancárias, números completos de cartão, CVV ou senhas.
- Dados pessoais e cartões cadastrados devem permanecer mínimos e protegidos localmente.
- Comunicação remota por HTTPS.
- Segredos de API exclusivamente no backend; nunca embutidos no APK.
- Logs sem dados financeiros pessoais ou informações sensíveis.
- Base local com migrations e política de backup documentada.
- Fontes e carimbos de data exibidos ao usuário.
- Conteúdo de terceiros tratado como dado não confiável e validado.
- Nenhuma operação de compra, aplicação ou resgate de investimento será executada pelo app nesta fase.

## Estratégia de testes

**Domínio e cálculos**
- Conversão entre taxas anuais/mensais e indexadores.
- Aportes no início/fim do período.
- Juros compostos e evolução do saldo.
- IR regressivo por prazo e incidência sobre rendimento.
- IOF por prazo quando aplicável.
- Produtos isentos.
- Inflação e rentabilidade real composta.
- Arredondamento e limites monetários.

**Dados**
- Mapeamento da planilha para entidades.
- Campos ausentes, formatos brasileiros, percentuais e datas.
- Cartões duplicados e categorias compostas.
- Benefícios associados a várias categorias.
- Regras de isenção com operadores E/OU.
- Ofertas vencidas e dados desatualizados.

**Integração e interface**
- Repositórios local/remoto e fallback offline.
- Atualizações com sucesso, timeout, rate limit e resposta inválida.
- Navegação, filtros, ordenação e estados vazios/erro/loading.
- Acessibilidade, tamanhos de tela e idioma pt-BR.
- Testes de regressão para importação e cálculo.

## Plano de implementação

1. **Fundação:** projeto Kotlin, Compose, navegação, tema, módulos, CI e banco Room.
2. **Importação:** parser da planilha, normalização, validação e carga inicial rastreável.
3. **Cartões:** catálogo, filtros, detalhes, comparação e metas de isenção.
4. **Benefícios:** Visa, Mastercard e Elo, elegibilidade e termos.
5. **Motor financeiro:** regras de tributação, juros, indexadores e testes determinísticos.
6. **Simulador:** formulário, cenários, resultados, gráficos e histórico.
7. **Renda fixa:** fontes, ingestão de ofertas, ranking e atualização.
8. **Painel e notificações:** indicadores, alertas e estado da atualização.
9. **Qualidade e release:** testes, acessibilidade, segurança, documentação e APK assinado.

## Build e execução

A configuração final de Gradle, versão mínima do Android, SDK e assinatura será definida na implementação. Com o ambiente Android configurado:

```bash
./gradlew test
./gradlew lint
./gradlew assembleDebug
./gradlew assembleRelease
```

O APK de desenvolvimento será gerado em `app/build/outputs/apk/debug/` e o de release em `app/build/outputs/apk/release/`, após configurar a assinatura. Não incluir keystore ou senhas no repositório.

## Estrutura de repositório planejada

```text
Financas-e-Beneficios/
├── app/
├── core/
│   ├── common/
│   ├── ui/
│   ├── network/
│   └── database/
├── domain/
├── data/
├── feature/
│   ├── dashboard/
│   ├── cards/
│   ├── fixedincome/
│   ├── simulator/
│   ├── benefits/
│   └── feeexemption/
├── backend/
├── docs/
│   ├── architecture/
│   ├── data-dictionary/
│   └── decisions/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

A estrutura acima é o destino arquitetural proposto; diretórios e módulos serão adicionados conforme a implementação real evoluir.

## Premissas e limitações

- Os valores da planilha são uma fotografia da data em que foram coletados, não uma fonte de mercado em tempo real.
- Benefícios e regras variam por emissor, variante do cartão, país, elegibilidade e data. A categoria da bandeira, isoladamente, não garante que todo cartão ofereça a mesma franquia.
- A disponibilidade de salas VIP, acessos de acompanhantes e custos pode mudar; sempre prevalece o regulamento vigente do emissor/programa.
- Taxas e ofertas de renda fixa podem mudar ou esgotar; a aplicação deverá exibir fonte e horário da consulta.
- Simulações são estimativas educacionais, sujeitas a risco, tributação e condições específicas do produto.
- A inclusão de FGTS, fundos e Tesouro exige modelos de cálculo próprios; não se deve aplicar automaticamente a fórmula de CDB.
- O aplicativo não substitui regulamentos oficiais, documentos de oferta ou orientação profissional.

## Contribuição e versionamento

- Commits preferencialmente no padrão Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `refactor:`, `build:`).
- Toda regra financeira nova deve incluir testes e referência da fonte/regra.
- Mudanças em esquemas Room devem incluir migration e teste.
- Mudanças em dados externos devem preservar origem, vigência e data de coleta.
- Pull requests devem descrever comportamento, testes executados e impactos em cálculos/dados.

## Licença

A definir antes de distribuir publicamente. Até lá, todos os direitos sobre o código e os materiais do projeto permanecem reservados ao titular do repositório.
