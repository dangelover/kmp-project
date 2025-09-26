package ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import data.ExpensesManager
import getColorsTheme
import model.Expense
import presentacion.ExpensesUiState
import utils.SwipeToDeleteContainer

@OptIn(ExperimentalFoundationApi::class)
@Composable
//cramos un composable que recibe como parametro un state y una funcion que recibe como paremtro
//un expense pero no retorna nada, esta funcion sera ejecutada en cada elemento de items
//el tercer parametro es para realizar eliminacion
fun ExpensesScreen(
    uiState: ExpensesUiState,
    onExpenseClick: (expense: Expense) -> Unit,
    onDeleteExpense: (expense: Expense) -> Unit
) {
    val colors = getColorsTheme()
    when (uiState) {
        is ExpensesUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is ExpensesUiState.Success -> {
            if (uiState.expenses.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "No expenses found, please add your first expense with the + symbol down below",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.body1
                    )
                }
            } else {
                //LazyColumn => componente diseñado para mostrar listas de elementos de forma eficientes, solo carga elementos
                //que se van a mostrar
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    //agregamos el spacedBy para que cada elemento que se ubique debajo del otro tenga un espacio
                    //de 8dp
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    //el stickyHeader nos permite colocar elementos y que no se deslicen
                    //al ser un elemento experimental se le tiene que agregar el
                    //@OptIn(ExperimentalFoundationApi::class)
                    stickyHeader {
                        Column(modifier = Modifier.background(colors.backgroundColor)) {
                            //Composables
                            ExpensesTotalHeader(uiState.total)
                            AllExpensesHeader()

                        }

                    }
                    //este componente items puede recibir lista o arreglo, en este caso usamos el que recibe la lista
                    //este items itera sobre nuestra lista y retornar un expense
                    //el segundo parametro es el key, mediante este key podemos hacer unico a cada elemento
                    //de nuestra lista y cada accion que realicemos sobre este elemento sera unicamente para este
                    //este key recibe como parametro un valor unico por cada elemento
                    items(items = uiState.expenses, key = { it.id }) { expense ->
                        SwipeToDeleteContainer(
                            item = expense,
                            onDelete = onDeleteExpense
                        ) {
                            //Composable
                            //declaramos un composable que recibe como parametro el expense y la funcion que recibimos como
                            //parametro al inicio, esta funcion solo afecta a este item porque esta asociado mediante el clicleable
                            //del card
                            //ES DECIR SI HACEMOS CLICK EN EL CARD ENTONCES SE EJECUTARA ESTA FUNCION PROPAGANDO HASTA EL INICIO
                            //DONDE SE USA COMO PARTE DE LA NAVEGACION
                            ExpensesItem(expense = expense, onExpenseClick = onExpenseClick)
                        }

                    }
                }
            }

        }

        is ExpensesUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Error: ${uiState.message}", style = MaterialTheme.typography.body1)
            }

        }
    }


}

@Composable
//creamos nuestra funcion compasable que va a recibir como parametro una variable de tipo double
fun ExpensesTotalHeader(total: Double) {
    Card(shape = RoundedCornerShape(30), backgroundColor = Color.Black, elevation = 5.dp) {
        //el box permite superponer un elemento con otro permitiendo alinear con el aligment
        //usamos el fillMaxWidth le indicamos que toma todo el ancho y con el height le damos una altura
        Box(
            modifier = Modifier.fillMaxWidth().height(130.dp).padding(16.dp),
            //centramos todos los elementos al centro del principio
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "$$total",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(modifier = Modifier.align(Alignment.CenterEnd), text = "USD", color = Color.Gray)


        }
    }
}

@Composable
fun AllExpensesHeader() {
    val colors = getColorsTheme()
    Row(
        modifier = Modifier.padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            //weight se usa en contenendores que soporten distribucion proporcional de espacio
            //como row column o box con arrangment.space
            //nos permite asignar una proporcion del espacio al componente
            //y 1f indica que el texto ocupara una unidad de peso proporcional al espacio restante
            //en este caso el text va a ocupar tanto espacion como sea necesario proporcionalmente
            modifier = Modifier.weight(1f),
            text = "All Expenses",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = colors.textColor
        )
        //nuestro boton solo ocupara el espacio necesario para su contenido
        Button(
            shape = RoundedCornerShape(50),
            onClick = {
                //crear click mas adelante
            },
            //usando la propiedad ButtonDefaults.buttonColors  podemos cambiar los colores de un botton
            colors = ButtonDefaults.buttonColors(backgroundColor = Color.LightGray),
            enabled = false
        ) {
            Text("View All")
        }
    }
}

@Composable
//creamos una funcion que va a recibir una variable de tipo Expense y una funcion lambda que recibe como parametro
//una variable de tipo expense, y como es Unit no es necesario hacer nada mas que solo propagar
//este evento ya que no devuelve nada al ser Unit
fun ExpensesItem(expense: Expense, onExpenseClick: (expense: Expense) -> Unit) {
    val colors = getColorsTheme()
    Card(
        //a nuestro card lo volvemos clickeable y al hacer click debe de ejecutar la funcion que recibimos como parametro
        //y le pasamos la funcion que recibimos como parametro
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp).clickable {
            onExpenseClick(expense)
        },
        backgroundColor = colors.ColorExpensesItem,
        shape = RoundedCornerShape(30)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            //el surface va a contener nuestro icono, tendra un tamaño de 50
            //bordes redondeados de 35 y el background de color purple
            Surface(
                modifier = Modifier.size(50.dp),
                shape = RoundedCornerShape(35),
                color = colors.purple
            ) {
                Image(
                    modifier = Modifier.padding(10.dp),
                    imageVector = expense.icon,
                    //este color filter nos permite darle el color blanco al icono
                    //usando el metodo tint
                    colorFilter = ColorFilter.tint(Color.White),
                    contentScale = ContentScale.Crop,
                    contentDescription = "Imagen Icono Expense Item"
                )
            }
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(
                    text = expense.category.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = colors.textColor
                )
                Text(
                    text = expense.description,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.Gray
                )
            }
            Text(
                text = "$${expense.amount}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = colors.textColor
            )

        }
    }
}