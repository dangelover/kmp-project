package navigation

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import data.ExpenseRepoImpl
import data.ExpensesManager
import getColorsTheme
import moe.tlaster.precompose.flow.collectAsStateWithLifecycle
import moe.tlaster.precompose.koin.koinViewModel
import moe.tlaster.precompose.navigation.NavHost
import moe.tlaster.precompose.navigation.Navigator
import moe.tlaster.precompose.navigation.path
import moe.tlaster.precompose.viewmodel.viewModel
import org.koin.core.parameter.parametersOf
import presentacion.ExpensesViewModel
import ui.ExpensesDetailScreen
import ui.ExpensesScreen

@Composable
//creamos nuestro composable que va a recibir como parametro una variable de tipo Navigator
//este viene del paquete que instalamos de precompose
fun Navigation(navigator: Navigator) {
    val colors = getColorsTheme()
//    val viewModel = viewModel(modelClass = ExpensesViewModel::class) {
//        //dentro le pasamos el viewModel que creamos, este recibe como parametro el repositorio
//        //y le pasamos la implementacion concretar de la interfaz y recordemos que este repository
//        //pide un expense manager y le pasammos nuestro expensemanager
//        //de esta forma creamos estariamos haciendo la injeccion de dependencias
//        ExpensesViewModel(ExpenseRepoImpl(ExpensesManager))
//
//    }
    val viewModel = koinViewModel(ExpensesViewModel::class) { parametersOf() }
    //Es un host de pantalla de destinos a los que vamos a poder navegar
    //contenendor de composables mediante un id unico puede abrir un composable
    //le agregamos el modifer para que cuando cambie de composable se le asigne un color al backgroud
    //recibe 2 parametros el navigator y el inicital route es decir la ruta inicial
    //esta es la manera de identificar la pantalla
    NavHost(
        modifier = Modifier.background(color = colors.backgroundColor),
        navigator = navigator,
        initialRoute = "/home"
    ) {
        //creamos la escena y le pasamos la ruta, con esta ruta es que abrimos la escena
        scene(route = "/home") {
            //adentro definimos la uistate
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            ExpensesScreen(uiState = uiState, onExpenseClick = { expense ->
                //aqui le estamos pasando la ruta para editar nuestro expense
                navigator.navigate("/addExpenses/${expense.id}")
            }, onDeleteExpense = { expenseToDelete ->
                viewModel.deleteExpense(expenseToDelete.id)
            })

        }
        //creamos la siguiente escena y la ruta que va a recibir un parametro que es el id
        //este parametro le colocamos ? porque puede venir null desde el add
        //backStackEntry => nos permite acceder a los datos de la ruta actual
        scene(route = "/addExpenses/{id}?") { backStackEntry ->
            //usamos el metodo path para extrar el valor del parametro {id} como un numero de tipo Long
            //si este valor no esta presente o no se puede convertir a long entonces devolvera null
            val idFromPath = backStackEntry.path<Long>("id")
            //primero verificamos que idFromPath no sea null mediante el ?,
            //si no es null entonces usamos let y en una funcion lamda le pasamos este parametro
            //no null (idFromPath) que podemos cambiarlo de nombre a id y ejecutar al funcion getExpenseWithID
            //para buscar el expense
            //podemos usar el if para determinar si es null o no pero es mas sencillo usando let y ?
            val expenseToEditOrAdd = idFromPath?.let { id -> viewModel.getExpenseWithID(id) }
            //Crear expenses
            //agregamos nuestro composable de ExpensesDetailScreen
            //este recibe como parametro un expense y ademas una funcion que recibe como parametro un expense
            //y dentro la funcion para volver hacia atras
            ExpensesDetailScreen(
                expenseToEdit = expenseToEditOrAdd,
                categoryList = viewModel.getCategories()
            ) { expense ->
                println("expense$expense")
                if (expenseToEditOrAdd == null) {
                    viewModel.addExpense(expense)
                } else {
                    viewModel.editExpense((expense))
                }
                navigator.popBackStack()

            }

        }
    }
}

fun main() {
    //es aqui donde creamos la instancia de la clase y la pasamos como parametro a nuestra clase Car
    //de esta forma ya no sera necesaria volver a crear la instancia, solo se crea una vez en toda la vida del app
    val car = Car(Engine(50))
    car.startCart()
}

//al crear una variable de tipo Engie estamos creando una referencia a nuestra clase
//o mejor dicho estamos realizadno una inyeccion de dependencias
class Car(private val engine: Engine) {
    fun startCart() {
        engine.start()
    }
}

class Engine(private val horsePower: Int) {
    fun start() {
        println("Se arranco el motor")
    }
}