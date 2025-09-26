package previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import data.ExpensesManager
import model.Expense
import model.ExpenseCategory
import presentacion.ExpensesUiState
import ui.AllExpensesHeader
import ui.ExpensesItem
import ui.ExpensesScreen
import ui.ExpensesTotalHeader

@Preview(showBackground = true)
@Composable
fun ExpensesTotalHeaderPreview() {
    Box(modifier = Modifier.padding(16.dp)) {

        ExpensesTotalHeader(total = 1028.8)

    }
}

@Preview(showBackground = true)
@Composable
fun AllExpensesHeaderPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        AllExpensesHeader()
    }
}

//@Preview
//@Composable
//fun ExpensesItemPreview() {
//    Box(modifier = Modifier.padding(16.dp)) {
//        ExpensesItem(
//            expense = ExpensesManager.fakeExpenseList[0], onExprenseClick = {})
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun ExpensesScreenPreview() {
//    val total = ExpensesManager.fakeExpenseList.sumOf { it.amount }
//    ExpensesScreen(
//        uiState = ExpensesUiState(expenses = ExpensesManager.fakeExpenseList, total),
//        onExprenseClick = {})
//}