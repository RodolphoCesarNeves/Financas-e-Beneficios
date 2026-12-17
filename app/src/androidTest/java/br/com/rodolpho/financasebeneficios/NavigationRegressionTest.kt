package br.com.rodolpho.financasebeneficios

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class NavigationRegressionTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dashboardOpensAndShowsEconomicIndicators() {
        composeRule.onNodeWithText("Seu painel financeiro").assertIsDisplayed()
        composeRule.onNodeWithText("Indicadores econômicos (Banco Central)").assertIsDisplayed()
    }

    @Test
    fun cardsScreenOpensAndShowsCatalog() {
        composeRule.onNodeWithText("Cartões").performClick()
        composeRule.onNodeWithText("Catálogo de cartões").assertIsDisplayed()
        composeRule.onNodeWithText("Buscar cartão, banco, bandeira ou categoria").assertIsDisplayed()
    }

    @Test
    fun investmentSimulatorOpensAndCalculates() {
        composeRule.onNodeWithText("Investimentos").performClick()
        composeRule.onNodeWithText("Simulador de investimentos").assertIsDisplayed()
        composeRule.onNodeWithText("Calcular rendimento líquido").performClick()
        composeRule.onNodeWithText("Montante líquido estimado").assertIsDisplayed()
    }

    @Test
    fun benefitsScreenOpensAndShowsCatalog() {
        composeRule.onNodeWithText("Benefícios").performClick()
        composeRule.onNodeWithText("Benefícios por bandeira").assertIsDisplayed()
        composeRule.onNodeWithText("Buscar benefício ou serviço").assertIsDisplayed()
    }
}
