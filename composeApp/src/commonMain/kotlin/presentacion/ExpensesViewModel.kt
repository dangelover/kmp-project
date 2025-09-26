package presentacion

import domain.ExpenseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import model.Expense
import model.ExpenseCategory
import moe.tlaster.precompose.viewmodel.ViewModel
import moe.tlaster.precompose.viewmodel.viewModel
import moe.tlaster.precompose.viewmodel.viewModelScope
//una clase que representa distintas subclases del mismo tipo
sealed class ExpensesUiState {
    //primer estado y usamos el objet porque no necesitamos retornar nada ni necesitamos pasar parametros
    object Loading: ExpensesUiState()
    //es el estado de cuando se dibuje la UI va a incluir la lista de expenses y el total
    data class Success(val expenses: List<Expense>, val total: Double):ExpensesUiState()
    //estado de error
    data class Error(val message: String): ExpensesUiState()
}

//data class ExpensesUiState(
//    val expenses: List<Expense> = emptyList(),
//    val total: Double = 0.0
//)

//cramos una clase de ViewModel llamado ExpensesViewModel que nos va a permitir gestionar
//los estos y la logica, reicibimos una instancia de ExpenseRepository como dependencia en el constructor de la
//clase
class ExpensesViewModel(private val repo: ExpenseRepository) : ViewModel() {
    //creamos una variable privada y usamos la clase MutableStateFlow de kotlin coroutines
    //nos proporciona una implementacion mutable de StateFlow -> es un flujo de datos reactivos
    //que emite un valor y se actulaiza automaticamente cada vez que su valor interno camvia
    //nos permite mantener un estado observable que puede ser modificado y recibe como parametro el estado inicial
    //el cual declaramos arriba mediante una data, el flujo de datos que va a gestionar son de tipo ExpensesUiState
    //
    private val _uiState = MutableStateFlow<ExpensesUiState>(ExpensesUiState.Loading)
    //usamos el metodo asStateFlow de nuestro _uiState para exponer un flujo de datos a otros componentes
    //(como UI) asegurando que el estado solo pueda ser cambiado desde dentro de la clase que lo posee
    //es inmutable
    //cada vez que modifiquemos el uiState al usar el asStateFlow emitimos a la UI
    val uiState = _uiState.asStateFlow()
    //repo.getAllExpenses()
//    private var allExpense: MutableList<Expense> = mutableListOf() 
    //inicializamos
    init {
        //getAllExpenses()
        getExpenseList()
    }
    private fun getExpenseList(){
        viewModelScope.launch {
            try {
                delay(1200)
                val expenses = repo.getAllExpenses()
                _uiState.value = ExpensesUiState.Success(expenses, expenses.sumOf { it.amount })
            }
            catch (e: Exception){
                _uiState.value = ExpensesUiState.Error(e.message ?: "Ocurrio un error")
            }
        }
    }
    private suspend fun updateExpenseList(){
//        viewModelScope.launch {
//            allExpense = repo.getAllExpenses().toMutableList()
//            updateState()
//        }
        try {
            val expenses = repo.getAllExpenses()
            _uiState.value = ExpensesUiState.Success(expenses, expenses.sumOf { it.amount })
        } catch (e: Exception){
            _uiState.value = ExpensesUiState.Error(e.message ?: "Ocurrio un error")
        }
    }
    private fun updateState(){
        //usamos el update para acutlizar el estado mediante una funcion lamda
        //que recibe el estado actual y devuelve un nuevo estado que reemplaza al anterior
        //_uiState.update { state ->
            //usamos el copu solo para actualizar ciertas propiedades de nuestro data class
            //state.copy(expenses = allExpense, total = allExpense.sumOf { it.amount })
        //}
    }
    private fun getAllExpenses(){
        //viewModelScope usamos el viewModelScope para ejecutar las corutinas
        //es ideal para operaciones asincrocnas vinculadas al cilo de vida del ViewModel
        //se cancela automaticamente cuando el viewmodel es destruido
        //launch es una funcion que inicia una nueva corutina sin bloquear el hilo principal
        //dentro de este bloque podemos realizar tareas asincronas como acceder a datos o actualizar el estado
//        viewModelScope.launch {
//            updateState()
//        }
//        repo.getAllExpenses()
//        updateExpenseList()
    }
    fun addExpense(expense: Expense){
//        viewModelScope.launch {
//            repo.addExpense(expense)
//            updateState()
//        }
        viewModelScope.launch {
            try {
                repo.addExpense(expense)
                updateExpenseList()
            }catch (e:Exception){
                _uiState.value = ExpensesUiState.Error(e.message ?: "Ocurrio un error")
            }
        }
//        repo.addExpense(expense)
//        updateExpenseList()
    }
    fun editExpense(expense: Expense){
//        viewModelScope.launch {
//
//            updateState()
//        }
        viewModelScope.launch {
            try {
                repo.editExpense(expense)
                updateExpenseList()
            }catch (e:Exception){
                _uiState.value = ExpensesUiState.Error(e.message ?: "Ocurrio un error")
            }
        }
//        repo.editExpense(expense)
//        updateExpenseList()
    }
    fun deleteExpense(id: Long){
        viewModelScope.launch {
            try {
                repo.deleteExpense(id)
                updateExpenseList()
            }catch (e: Exception){
                _uiState.value = ExpensesUiState.Error(e.message ?: "Ocurrio un error")
            }
        }

    }
    fun getCategories(): List<ExpenseCategory> {
        return repo.getCategories()
    }
    fun getExpenseWithID(id: Long): Expense?{
        //return allExpense.first{it.id==id};
        //accedemos al valor actual del flujo del estado _uiState
        //intentamos convertir el valor actual del _uiState al tipo ExpensesUiState.Success con el as
        //si la conversion no es posible debido a que el estado es loading o error devuelve null
        //si la conversion fu exitosa obtenemos toda la lista de expenses y usamos firstOrNull para obtener el expense de acuerdo al id
        return (_uiState.value as? ExpensesUiState.Success)?.expenses?.firstOrNull {it.id == id}
    }
}