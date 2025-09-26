import androidx.compose.foundation.shape.AbsoluteCutCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
//como la funcion MaterialTheme retorna un Composable entonces este mismo lo pasamos como parametro
//para que al composble que le pasemos le afecte el tema que estamos creando
fun AppTheme(content: @Composable () -> Unit) {
    //usamos el metodo MaterialTheme para definir el tema de nuestra aplicacion
    //primero configuramos el color y este lo obtenemos desde MaterialTheme.colors
    //y usando copy vamos a modificar un solo parametro en este caso primary y le damos color.black
    //el metodo copy nos permite crear copias unicamente de los valores que le pasamos como parametro
    MaterialTheme(
        colors = MaterialTheme.colors.copy(primary = Color.Black),
        shapes = MaterialTheme.shapes.copy(
            small = AbsoluteCutCornerShape(0.dp),
            medium = AbsoluteCutCornerShape(0.dp),
            large = AbsoluteCutCornerShape(0.dp)
        )
    ) {
        content()
    }
}
//esta es una funcion composable que va a usar otro commposable por eso lleva minuscula
//y va a retornar un dato de tipo DarkModeColors
@Composable
fun getColorsTheme(): DarkModeColors{
    val isDarkMode = false
    val Purple = Color(0xFF6A66FF)
    val ColorExpensesItem = if (isDarkMode) Color(0xFF090808) else Color(0xFFF1F1F1)
    val BackgroundColor = if (isDarkMode) Color(0XFF1E1C1C) else Color.White
    val TextColor = if (isDarkMode) Color.White else Color.Black
    val AddIconColor = if (isDarkMode) Purple else Color.Black
    val ColorArrowRound = if (isDarkMode) Purple else Color.Gray.copy(alpha = .2f)
    return DarkModeColors(
        purple=Purple,
        ColorExpensesItem = ColorExpensesItem,
        backgroundColor = BackgroundColor,
        textColor = TextColor,
        addIconColor = AddIconColor,
        colorArrowRound = ColorArrowRound,
    )
}
//data clase que contiene los colores
data class DarkModeColors (
    val purple: Color,
    val ColorExpensesItem: Color,
    val backgroundColor: Color,
    val textColor: Color,
    val addIconColor: Color,
    val colorArrowRound: Color


)