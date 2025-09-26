package ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import data.TitleTopBarTypes
import getColorsTheme
import kotlinx.coroutines.launch
import model.Expense
import model.ExpenseCategory

@Composable
//le pasamos como parametro expenseToEdit de tipo Expense pero lo inicializamos como null
//porque esta pantalla tambien servira para agregar expenses
fun ExpensesDetailScreen(
    expenseToEdit: Expense? = null,
    categoryList: List<ExpenseCategory>,
    addExpenseAndNavigateBack: (Expense) -> Unit
) {
    val colors = getColorsTheme()
    //verificamos el valor del amount, si viene en null entonces le colocamos 0.0
    var price by remember { mutableStateOf(expenseToEdit?.amount ?: 0.0) }
    var description by remember { mutableStateOf(expenseToEdit?.description ?: "") }
    var expenseCategory by remember { mutableStateOf(expenseToEdit?.category?.name ?: "") }
    //esta es la categoria seleccionada cuando se despliega
    var categorySelected by remember {
        mutableStateOf(
            expenseToEdit?.category?.name ?: "Selected a category"
        )
    }

    //este es nuestro modal para elegir las categorias
    //vamos a guardar el estado  de nuestro ModalBottomSheetValue
    //como estado inicial lo declaramos como oculto
    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden
    )
    //esta variabble que viene de LocalSoftwareKeyboardController nos va a permitir esconder el teclado cuando se
    //habra nuestro modal de categorias
    val keyboardController = LocalSoftwareKeyboardController.current
    //esta varaible va a ser un scope de corutina va a ejecutar transacciones y no bloquear la ui por detras
    val scope = rememberCoroutineScope()
    //es una funcion que se ejecuta solo cuando un valor cambia
    //le pasamos como parametro un efecto en este caso nuestro modal de categorias
    //cada vez que este se habra tiene que realizar una accion
    LaunchedEffect(sheetState.targetValue) {
        //si el valor del sheetState es que esta abierto entonces escondemos el teclado con el metodo hide
        if (sheetState.targetValue == ModalBottomSheetValue.Expanded) {
            keyboardController?.hide()
        }
    }
    //vamos a usar este composable para crear el modal, pide el sheetsate y el contenido del sheet
    ModalBottomSheetLayout(
        sheetState = sheetState,
        sheetContent = {
            CategoryBottomSheetContent(categoryList) { ec ->
                //el valor que recibimos al hacer click en cada categoria
                //lo vamos a usar para asignar un valor a nuestros state y nuestro scope
                expenseCategory = ec.name
                categorySelected = ec.name
                scope.launch {
                    sheetState.hide()
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 16.dp, horizontal = 16.dp),

            ) {
            ExpenseAmount(
                priceContent = price, onPriceChange = {
                    //acutalizamos el valor de nuestra variable price con el valor que recibimos de nuestra funcion
                    price = it
                },
                keyboardController = keyboardController
            )
            Spacer(modifier = Modifier.height(30.dp))
            ExpenseTypeSelector(
                categorySelected = categorySelected,
                //ejecutamos nuestra funcion lambda y lo que va dentro de las llaves es la logica
                //que se va a ejecutar
                openBottomSheet = {
                    //en este caso vamos a iniciar una nueva corutina en el scope proporcionado
                    //esto es necesario para que no se bloquee la ui justo cuando desplegamos el modal de categorias
                    scope.launch {
                        sheetState.show()
                    }
                })
            Spacer(modifier = Modifier.height(30.dp))
            ExpenseDescription(
                descriptionContent = description,
                onDescriptionChange = {
                    description = it
                },
                keyboardController = keyboardController
            )
            Spacer(modifier = Modifier.weight(1f))
            Button(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(45)),
                onClick = {
                    val expense = Expense(
                        amount = price,
                        //vamos a usar el metodo valueOf del enum para crear un nuevo expense
                        //este metodo va a buscar el expenseCategory dentro del enum
                        //y le va a asignar a category
                        category = ExpenseCategory.valueOf(expenseCategory),
                        description = description
                    )
                    //verificamos si expenseToEdit tiene valores y buscamos ese id
                    //si es que existe entonces el unico valor que se va a mantener es el id
                    //de la expensa que queremos editar, tomamos ese id y se lo pasamos al expense
                    //que estamos editando
                    val expenseFromEdit = expenseToEdit?.id?.let { expense.copy(id = it) }
                    println("error: $expenseFromEdit")
                    println("error: $expense")
                    addExpenseAndNavigateBack(expenseFromEdit ?: expense)
                },
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = colors.purple,
                    contentColor = Color.White
                ),
                enabled = price != 0.0 && description.isNotBlank() && expenseCategory.isNotBlank()
            ){
                expenseToEdit?.let {
                    Text(text = TitleTopBarTypes.EDIT.value)
                    return@Button
                }
                Text(text = TitleTopBarTypes.ADD.value)
            }
        }
    }


}

@Composable
//el primero sera la categoria seleccionada cuando se va a editar el expense
//funcion que vamos a usar para abrir el modal para poder seleccionar una categoria
fun ExpenseTypeSelector(categorySelected: String, openBottomSheet: () -> Unit) {
    var colors = getColorsTheme()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                modifier = Modifier.padding(bottom = 16.dp),
                text = "Expenses made for",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Gray
            )
            Text(
                text = categorySelected,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textColor
            )
        }
        IconButton(
            modifier = Modifier.clip(RoundedCornerShape(35)).background(colors.colorArrowRound),
            onClick = {
                //en kotlin podemos llamar a la funciones de dos formas
                //openBottomSheet() => invocacion directa o
                //openBottomSheet.invoke() => invocacion explicita
                //no hay diferencia entre ambas ya que las dos ejecutan la funcion lamda
                openBottomSheet.invoke()
            }) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Button Expense Type",
                tint = colors.textColor
            )
        }
    }

}

@Composable
fun ExpenseDescription(
    descriptionContent: String,
    onDescriptionChange: (String) -> Unit,
    keyboardController: SoftwareKeyboardController?
) {
    var text by remember { mutableStateOf(descriptionContent) }
    val colors = getColorsTheme()
    Column {
        Text(
            text = "Description",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Gray
        )
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = text,
            onValueChange = { newText ->
                if (newText.length <= 200) {
                    text = newText
                    onDescriptionChange(newText)
                }
            },
            singleLine = true,
            colors = TextFieldDefaults.textFieldColors(
                textColor = colors.textColor,
                backgroundColor = colors.backgroundColor,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                unfocusedLabelColor = Color.Transparent
            ),
            textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                }
            )
        )
        Divider(color = Color.Black, thickness = 2.dp)

    }


}

@Composable
//creamos la funcion para ingresar el precio, va a recibir el price de tipo double
//una funcion que ira cambiando cada vez que se agrege o quite un numero que va a recibir un
//parametro de tipo double y no va a retornar nada
//y una variable de tipo SoftwareKeyboardController que puede venir null
fun ExpenseAmount(
    priceContent: Double,
    onPriceChange: (Double) -> Unit,
    keyboardController: SoftwareKeyboardController?
) {
    val colors = getColorsTheme()
    var text by remember { mutableStateOf("$priceContent") }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Amount",
            fontSize = 20.sp,
            color = Color.Gray,
            fontWeight = FontWeight.SemiBold
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = text,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textColor
            )
            TextField(
                modifier = Modifier.weight(1f),
                value = text,
                onValueChange = { newText ->
                    //usando el filter vamos a permitir que solo se imgresen caracteres que sean digitos
                    //o un punto para los digitos usamos el metodo isDigit
                    val numericText = newText.filter { it.isDigit() || it == '.' }
                    //vamos a verificar si numericText no este vacio con el metodo isNotEmpty
                    //y si solo tiene un punto con el count
                    text = if (numericText.isNotEmpty() && numericText.count { it == '.' } <= 1) {
                        //usamos el trycatch por si surge algun error
                        try {
                            //convertimos el numericText en double con el metodo toDouble
                            //y ejectuamos la funcion onPriceChange pasando el valor convertido
                            val newValue = numericText.toDouble()
                            onPriceChange(newValue)
                            //y retornamos el numericText como nuevo valaor hacia text
                            numericText
                        } catch (e: NumberFormatException) {
                            //si surge algun error entonces retornamos cadena vacia
                            ""
                        }
                    } else {
                        //si es que no cumple las condiciones anteriores
                        //ejecutamos la funcion onPriceChange pasandole 0.0
                        onPriceChange(0.0)
                        //y retornamos cadena vacia
                        ""
                    }
                },
                //vamos a configurar el tipo de teclado que se le va a mostrar al usuario
                //usando keyboardOptions y usando el copy vamos a modificar solo ciertos parametros
                //keyboardType=> el tipo de teclado sera para numeros decimales incluyendo el .
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Decimal,
                    //con esta propiedad definimos la accion que se mostrara en el teclado virtual
                    //en lugar de enter ira el check
                    //ImeAction.Done => al precionar el check entonces finaliza la edicion
                    imeAction = ImeAction.Done
                ),
                //keyboardActions => esta propiedad define lo que sucede cuando se interatuca con el boton
                //de accion imeAction
                keyboardActions = KeyboardActions(
                    //cuando se preciona el boton entonces se ejecuta el metodo hide de keyboardController
                    //ocultando el tecaldo virtual
                    onDone = {
                        keyboardController?.hide()
                    }
                ),
                //definimos que sea solo una linea
                singleLine = true,
                //definimos el color para el focus cuando pierde el focus
                colors = TextFieldDefaults.textFieldColors(
                    textColor = colors.textColor,
                    backgroundColor = colors.backgroundColor,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    unfocusedLabelColor = Color.Transparent
                ),
                textStyle = TextStyle(fontSize = 35.sp, fontWeight = FontWeight.ExtraBold)
            )
            Text(
                text = "USD",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Gray
            )
        }
        //el divisor mediante esta propiedad thickness le indicamos el grosor
        Divider(color = Color.Black, thickness = 2.dp)
    }
}

@Composable
//este composable va a recibir la lista de categorias y una funcion que se ejecutara cuando se cliquea una categoria
private fun CategoryBottomSheetContent(
    categories: List<ExpenseCategory>,
    onCategorySelected: (ExpenseCategory) -> Unit
) {
    //este composable permite mostrar elementos en forma de cuadricula
    LazyVerticalGrid(
        modifier = Modifier.padding(16.dp),
        columns = GridCells.Fixed(3),
        verticalArrangement = Arrangement.Center,
        horizontalArrangement = Arrangement.Center
    ) {
        items(categories) { category ->
            CategoryItem(category, onCategorySelected)
        }
    }

}

@Composable
//State Hosting => nos permite hostear el estado en el composable principal y no tener estados en composables que no
//deben manejar estados
fun CategoryItem(category: ExpenseCategory, onCategorySelected: (ExpenseCategory) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(8.dp).clickable {
            onCategorySelected(category)
        },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            modifier = Modifier.size(40.dp).clip(CircleShape),
            imageVector = category.icon,
            contentDescription = "Category icon",
            contentScale = ContentScale.Crop
        )
        Text(text = category.name)
    }
}