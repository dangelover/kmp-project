package domain

import model.Expense
import model.ExpenseCategory

interface ExpenseRepository {
    //creamos un metodo que se tiene que implementar por aquellas clases que hereden de esta interfaz
    //este metodo va a retornar una lista de expenses
    suspend fun getAllExpenses(): List<Expense>
    suspend fun addExpense(expense: Expense)
    suspend fun editExpense(expense: Expense)
    fun getCategories():List<ExpenseCategory>
    suspend fun deleteExpense(id: Long)
}