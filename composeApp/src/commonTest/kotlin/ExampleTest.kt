//import model.Expense
//import model.ExpenseCategory
//import kotlin.test.Test
//import kotlin.test.assertContains
//import kotlin.test.assertEquals
//import kotlin.test.assertNotEquals
//
//class ExampleTest {
//    //usamos este decorador para realizar test
//    @Test
//    fun myFirsTest() {
//        //Given => dado cierto valor
//        val x = 5
//        val y = 10
//        //When => cuando realizamos cierta tarea llamamos cierto metodo
//        val result = x + y;
//        //Then => entonces quuiero obtener un resultado
//        assertEquals(15, result)
//    }
//
//    @Test
//    fun mySecondTest() {
//        //Given => dado cierto valor
//        val x = 5
//        val y = 10
//        //When => cuando realizamos cierta tarea llamamos cierto metodo
//        val result = x + y;
//        //Then => entonces quuiero obtener un resultado
//        assertNotEquals(10, result)
//    }
//
//    @Test
//    fun expense_model_list_test() {
//        //Given
//        val expenseList = mutableListOf<Expense>();
//        val expense = Expense(
//            id = 1,
//            amount = 4.5,
//            category = ExpenseCategory.CAR,
//            description = "Combustible"
//        )
//        //When
//        expenseList.add(expense)
//
//        //Then
//        //buscamos si en la lista esta el expense que declaramos anteriormente
//        //esta funcion recibe la lista como primer paraemtro y el elemento que qqueremos verificar
//        assertContains(expenseList, expense)
//    }
//    @Test
//    fun expense_model_param_test_success(){
//        //Given
//        val expenseList = mutableListOf<Expense>();
//        val expense = Expense(
//            id = 1,
//            amount = 4.5,
//            category = ExpenseCategory.OTHER,
//            description = "Combustible"
//        )
//        val expense2 = Expense(
//            id = 2,
//            amount = 4.5,
//            category = ExpenseCategory.OTHER,
//            description = "Limpieza"
//        )
//        //When
//        expenseList.add(expense)
//        expenseList.add(expense2)
//
//        //Then
//        //buscamos si en la lista esta el expense que declaramos anteriormente
//        //esta funcion recibe la lista como primer paraemtro y el elemento que qqueremos verificar
//        assertEquals(expense.category, expense.category)
//    }
//    @Test
//    fun expense_model_param_test_fail(){
//        //Given
//        val expenseList = mutableListOf<Expense>();
//        val expense = Expense(
//            id = 1,
//            amount = 4.5,
//            category = ExpenseCategory.CAR,
//            description = "Combustible"
//        )
//        val expense2 = Expense(
//            id = 2,
//            amount = 4.5,
//            category = ExpenseCategory.OTHER,
//            description = "Limpieza"
//        )
//        //When
//        expenseList.add(expense)
//        expenseList.add(expense2)
//
//        //Then
//        //buscamos si en la lista esta el expense que declaramos anteriormente
//        //esta funcion recibe la lista como primer paraemtro y el elemento que qqueremos verificar
//        assertNotEquals(expense.category, expense2.category)
//    }
//}