package br.com.rodolpho.financasebeneficios

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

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
    fun cardsScreenOpensAndShowsCatalogAndSearch() {
        composeRule.onNodeWithText("Cartões").performClick()
        composeRule.onNodeWithText("Catálogo de cartões").assertIsDisplayed()
        composeRule.onNodeWithText("Buscar cartão, banco, bandeira ou categoria").assertIsDisplayed()
    }

    @Test
    fun investmentScreenOpens() {
        composeRule.onNodeWithText("Investimentos").performClick()
        composeRule.onNodeWithText("Simulador de investimentos").assertIsDisplayed()
    }

    @Test
    fun benefitsScreenOpensAndShowsSearch() {
        composeRule.onNodeWithText("Benefícios").performClick()
        composeRule.onNodeWithText("Benefícios por bandeira").assertIsDisplayed()
        composeRule.onNodeWithText("Buscar benefício ou serviço").assertIsDisplayed()
    }

    @Test
    fun feeWaiverTrackerTabOpens() {
        composeRule.onNodeWithText("Benefícios").performClick()
        composeRule.onNodeWithText("Isenção").performClick()
        composeRule.onNodeWithText("Acompanhamento de metas de isenção").assertIsDisplayed()
    }
}
