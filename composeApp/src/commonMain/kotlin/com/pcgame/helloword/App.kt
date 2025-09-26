package com.pcgame.helloword

import AppTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import data.ExpenseRepoImpl
import data.ExpensesManager
import data.TitleTopBarTypes
import getColorsTheme
import moe.tlaster.precompose.PreComposeApp
import moe.tlaster.precompose.flow.collectAsStateWithLifecycle
import moe.tlaster.precompose.navigation.Navigator
import moe.tlaster.precompose.navigation.path
import moe.tlaster.precompose.navigation.rememberNavigator
import moe.tlaster.precompose.viewmodel.ViewModel
import moe.tlaster.precompose.viewmodel.viewModel
import navigation.Navigation
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinContext
//import org.koin.core.context.KoinContext
import presentacion.ExpensesUiState
import presentacion.ExpensesViewModel

import primerproyecto.composeapp.generated.resources.Res
import primerproyecto.composeapp.generated.resources.compose_multiplatform
import ui.ExpensesScreen
import kotlin.math.roundToInt

@Composable
@Preview
fun App() {
    PreComposeApp {
        val colors = getColorsTheme()


        KoinContext {


            //vamos a crear nuestro viewModel y especificmaos que el viewmodel que vamos a usar es de tipo ExpensesViewModel

            //val viewModel = viewModel (modelClass = ExpensesViewModel::class){
            //dentro le pasamos el viewModel que creamos, este recibe como parametro el repositorio
            //y le pasamos la implementacion concretar de la interfaz y recordemos que este repository
            //pide un expense manager y le pasammos nuestro expensemanager
            //de esta forma creamos estariamos haciendo la injeccion de dependencias
            //ExpensesViewModel(ExpenseRepoImpl(ExpensesManager))

            //}
            //creamos una referencia al estado de la UI expuesto como un stateflow desde el viewModel que creamos
            //collectAsStateWithLifecycle => usamos este metodo para recoger el flujo es decir el stateflow
            //y lo convertimos en un compose reactivo, de esta forma nos aseguramos que la recoleccion este vinculado
            //al ciclo de vida del composable
            //ahora uiState es un estado observable por jetpack compose que refleja los datos actuales de la ui

            //collectAsStateWithLifecycle cuando el ciclo de vida cambia es decir cuando se pasa a otra pantalla
            //se cierra o se cambia de posicion el phone hace que el estado deje de emitirse del viewModel haci esta pantall
            // cuando no se esta referenciando la vista que usa este estado
            //esto es efectivo porque cada vez que el estado cambien entonces tambien cambia el composable
            //val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val total = ExpensesManager.fakeExpenseList.sumOf { it.amount }
            val rounded = (total * 100.0).roundToInt() / 100

            AppTheme {
                //representacion de nuestra pantalla que acepta diferentes configuraciones
                //para la creacionde la pantalla tales como el top bar, acciones en el top bar
                //el floatingaccionbutton
                //rememberNavigator => esta funcion nos permite recordar las pantallas que vamos navegando
                val navigator = rememberNavigator()
                val titleTopBar = getTitleTopAppBar(navigator)
                val isEditOrAddExpenses = titleTopBar != TitleTopBarTypes.DASHBOARD.value
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            elevation = 0.dp,
                            title = {
                                Text(text = titleTopBar, fontSize = 25.sp, color = colors.textColor)

                            },
                            navigationIcon = {
                                if (isEditOrAddExpenses) {
                                    IconButton(
                                        onClick = {
                                            //cuando hagamos click vamos a volver hacia atras
                                            navigator.popBackStack();
                                        }
                                    ) {
                                        Icon(
                                            modifier = Modifier.padding(start = 16.dp),
                                            imageVector = Icons.Default.ArrowBackIosNew,
                                            tint = colors.textColor,
                                            contentDescription = "back arrow icon"
                                        )
                                    }

                                } else {
                                    Icon(
                                        modifier = Modifier.padding(start = 16.dp),
                                        imageVector = Icons.Default.Apps,
                                        tint = colors.textColor,
                                        contentDescription = "Dashboard icon"
                                    )
                                }
                            },
                            backgroundColor = Color.White
                        )

                    },
                    floatingActionButton = {
                        if (!isEditOrAddExpenses) {
                            FloatingActionButton(
                                modifier = Modifier.padding(8.dp),
                                onClick = {
                                    navigator.navigate("/addExpenses")
                                },
                                shape = RoundedCornerShape(50),
                                backgroundColor = colors.addIconColor,
                                contentColor = Color.White
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    tint = Color.White,
                                    contentDescription = "Floating icon"
                                )
                            }
                        }
                    }
                ) {
                    //dentro de nuestro Scaffold colocamos nuestro composable Navigation y le pasamos nuestro navigator
                    Navigation(navigator)
                }
            }
        }
    }

}

@Composable
//vamos a recibir como parametro el navigator para saber donde estamos en que pantalla
fun getTitleTopAppBar(navigator: Navigator): String {
    var titleTopBar = TitleTopBarTypes.DASHBOARD
    //vamos a usar el metodo navigator.currentEntry para emtiri la entrada de la navegacion actual es decir la rut activa
    //luego usando collectAsState convertimos este flujo en un state para que se puede observable en el composable
    //luego con el value obtenemos el valor actual del estado observado y accedemos a la ruta usando route y esto lo comparamos con equals
    val isOnAddExpense =
        navigator.currentEntry.collectAsState(null).value?.route?.route.equals("/addExpenses/{id}?")
    if (isOnAddExpense) {
        titleTopBar = TitleTopBarTypes.ADD
    }
    //ahora si en nuestra ruta del path esta el id de tipo long entonces significa que estamos editando
    val isOnEditExpense = navigator.currentEntry.collectAsState(null).value?.path<Long>("id")
    isOnEditExpense?.let {
        titleTopBar = TitleTopBarTypes.EDIT
    }
    return titleTopBar.value

}