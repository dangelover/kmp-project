package data

import model.Expense
import model.ExpenseCategory
import kotlin.math.exp
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
//vamos a crear un singleton, solo se instancia una vez y ya no es necesario volver a instanciar cada rato
object ExpensesManager {

    private var currentId = 1L
    @OptIn(ExperimentalUuidApi::class)
    val randomUuid = Uuid.random().toString()

    //creamos una lista mutable para poder agregar mas valores a nuestra lista o quitar, ya que esto nos
    //permiten las listas mutables
    val fakeExpenseList = mutableListOf(
        Expense(
            id = currentId++,
            amount = 70.0,
            category = ExpenseCategory.GROCERIES,
            description = "Weekly buy"
        ),
        Expense(
            id = currentId++,
            amount = 10.2,
            category = ExpenseCategory.SNACKS,
            description = "Hommies"
        ),
        Expense(
            id = currentId++,
            amount = 2100.00,
            category = ExpenseCategory.CAR,
            description = "Audi A1"
        ),
        Expense(
            id = currentId++,
            amount = 120.00,
            category = ExpenseCategory.PARTY,
            description = "Weekend party"
        ),
        Expense(
            id = currentId++,
            amount = 25.0,
            category = ExpenseCategory.HOUSE,
            description = "Cleaning "
        ),
        Expense(
            id = currentId++,
            amount = 125.0,
            category = ExpenseCategory.OTHER,
            description = "Services"
        )


    )
    fun addNewExpense(expense: Expense){
        println("expenseadd$expense")
        //usando la funcion add podemos agregar mas elementos a nuestra lista
        //y usamos copy solo para modificar ciertos parametros en este caso el id
        fakeExpenseList.add(expense.copy(id = currentId++))
    }
    fun editExpense(expense: Expense){
        //usando el metodo indexOfFirst buscamos el primer indice que encuentre
        val index = fakeExpenseList.indexOfFirst{fakeExpense ->
            fakeExpense.id == expense.id
        }
        if (index != 1){
            fakeExpenseList[index] = fakeExpenseList[index].copy(
                amount = expense.amount,
                category = expense.category,
                description = expense.description
            )
        }
    }
    fun deleteExpense(expense: Expense): List<Expense>{
        val index = fakeExpenseList.indexOfFirst { x -> x.id == expense.id }
        if ( index != -1){
            fakeExpenseList.removeAt(index)
        }
        return fakeExpenseList
    }
    fun getCategories(): List<ExpenseCategory>{
        //vamos a retornar una lista inmutable
        return listOf(
            ExpenseCategory.GROCERIES,
            ExpenseCategory.PARTY,
            ExpenseCategory.SNACKS,
            ExpenseCategory.COFFEE,
            ExpenseCategory.CAR,
            ExpenseCategory.HOUSE,
            ExpenseCategory.OTHER,
        )
    }
}