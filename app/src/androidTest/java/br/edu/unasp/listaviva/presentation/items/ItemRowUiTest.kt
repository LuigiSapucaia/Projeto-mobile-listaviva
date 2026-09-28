package br.edu.unasp.listaviva.presentation.items

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.unasp.listaviva.domain.model.Item
import br.edu.unasp.listaviva.presentation.components.ItemRow
import br.edu.unasp.listaviva.ui.theme.ListaVivaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ItemRowUiTest {

    @get:Rule val composeRule = createComposeRule()

    @Test
    fun nome_e_quantidade_do_item_aparecem_na_tela() {
        val item = Item(
            id = 1, listId = 1, categoryId = null, name = "Detergente", quantity = 2,
            isDone = false, extras = emptyMap(), sortOrder = 0, createdAt = 0
        )
        composeRule.setContent {
            ListaVivaTheme {
                ItemRow(item, onToggleDone = {}, onClick = {}, onDelete = {})
            }
        }
        composeRule.onNodeWithText("Detergente").assertIsDisplayed()
        composeRule.onNodeWithText("Qtd: 2").assertIsDisplayed()
    }
}
