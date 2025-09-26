package utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissState
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.rememberDismissState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterialApi::class)
@Composable
//funcion que se puede aplicar a cualquier tipo de composable
fun <T> SwipeToDeleteContainer(
    //tiene como parametro un item este item es el componente al cual se le va aplicar
    item: T,
    //luego un callback que se ejecutara y no retornara nada
    onDelete: (T) -> Unit,
    //una animacion cuando ya se elimine el elemento
    animationDuration: Int = 500,
    //el contenido de tipo composable que va tener esta animacion
    content: @Composable (T) -> Unit

) {
    //creamos una varaible para recordar el estado una vez eliminado el expese
    var isRemoved by remember {
        mutableStateOf(false)
    }
    //con este codigo vamos a configurar el estado de DismissState
    //esta varaible va a recordar el estado
    //va a almacenar un objeto DismissState creado mediante la funcion rememberDismissState
    //esta funcion proporciona un estado recordado para manejar el proceso de deslizamiento
    val state = rememberDismissState(
        //recibe como parmetro confirmStateChange
        //este parametro permite ejecutar una funcion cada vez que el estado de deslizamiento cambia
        confirmStateChange = { value ->
            //si se paso de derecha a izquierda entonces el valor de la variable isRemove cambia a true
            if (value == DismissValue.DismissedToStart) {
                isRemoved = true
                true
            } else {
                false
            }
        }
    )
    //composable que ejecuta corrutinas en base a key en este caso el key es isRemoved
    LaunchedEffect(key1 = isRemoved) {
        //si isRemoved ES TRUE entonces se lanza un delay y se ejcuta el onDelete
        if (isRemoved) {
            delay(animationDuration.toLong())
            onDelete(item)
        }
    }
    //este composable anima la entrada y salida de su contenido en funcion de la visibilidad
    AnimatedVisibility(
        //propiedad que definie si se muestra o no el contenido
        visible = !isRemoved,
        //define como debe de animarse el contenido al salir
        //usamos shrinkVertically para la animacion que saldra hacia arriba
        //hay otro horizontal
        //y con animationSpec le indicamos como se realizara la animacion le pasamos tween para la duracion
        exit = shrinkVertically(
            animationSpec = tween(durationMillis = animationDuration),
            //con esta propiedad le indicamos hacia donde se tiene que encoger el contenido es decir hacia la parte superior
            shrinkTowards = Alignment.Top
        ) + fadeOut() // añade un efecto de desbanecimiento
    ) {
        //este composable permite implementar gestos de deslizamiento para realizar acciones
        SwipeToDismiss(
            //le indicamos el estado mediante el state esta variable se configura mediante rememberDismissState
            state = state,
            //espeficicamos que contenido queremos que aparesca mientras se realiza el gesto en este gasto usamos el composable que creamos
            background = {
                DeleteBackGround(swipeDismissState = state)
            },
            //dismissContent => define el contenido principal que puede deslizarse
            dismissContent = { content(item) },
            //mediante esta propeidad indicamos las direcciones permitidas para el gesto de deslizamiento
            //en este caso solo hacia la izquierda o desde el final al inicio
            directions = setOf(DismissDirection.EndToStart)
        )
    }
}

@OptIn(ExperimentalMaterialApi::class)
//creamos el composable para poder generar un box rojo con un icono
@Composable
//recibe el stado de tipo DismissState => este estado generalmente se utiliza con un componente llamado SwipeToDismiss
//este componente detecta gestos de deslizamineto(swipe) y permite saber en que direccion se esta deslizando el contenido
fun DeleteBackGround(
    swipeDismissState: DismissState
) {
    //si la direccion de deslizamiento es de dercha a izquierda entonces el color sera rojo el background
    val color = if (swipeDismissState.dismissDirection == DismissDirection.EndToStart) {
        Color.Red
        //sino sera transparente
    } else Color.Transparent
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = color, shape = RoundedCornerShape(30))
            .padding(horizontal = 16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = null,
            tint = Color.White
        )
    }
}
