package data

import com.expenseApp.db.Database
import domain.ExpenseRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import model.Expense
import model.ExpenseCategory
import model.NetworkExpense

private const val BASE_URL = "http://172.26.48.1:8080"

//a nuestra clase le pasamos como dependencia un objeto de tipo ExpensesManager para acceder a sus metodos
//a travez de su constructor primario
//este sera privado, a esto se le conoce como injeccion de dependencias
//cuando nosotros pasamos otra clase otro objeto dentro de una clase extendemos las funcionalidades
//a la otra clase
class ExpenseRepoImpl(
//    private val expenseManager: ExpensesManager,
    private val appDataBase: Database,
    //creamos la variable de tipo HttpClient de ktor
    private val httpClient: HttpClient
) : ExpenseRepository {
    private val queries = appDataBase.expensesDbQueries
    override suspend fun getAllExpenses(): List<Expense> {
        //Buscar informacion al servidor
        //guardar informacion en mi base de datos local
        //usar informacion local guardada en mi base de datos
        //si la base de datos local esta vacia entonces hacemos un llamado a nuestro back
        return if (queries.selectAll().executeAsList().isEmpty()) {
            //usamos el metodo get y le pasamos como parametro la url de nuestra api
            //luego usamos el metodo body para deserializar el contenido del cuerpo de la respuesta
            //y lo pasamos a una lista de tipo NetworkExpense recordemos que esta data class
            //ya ha sido deserealizado
            val networkResponse = httpClient.get("$BASE_URL/expenses").body<List<NetworkExpense>>()
            if (networkResponse.isEmpty()) return emptyList()
            //ahora nuestra lista la mapeamos y la transformamos usando map en una lista de expense
            val expenses = networkResponse.map { networkExpense ->
                Expense(
                    id = networkExpense.id,
                    amount = networkExpense.amount,
                    //para buscar la categoria usamos el metodo valueOf y le pasamos como parametro el nombre de la categoria
                    category = ExpenseCategory.valueOf(networkExpense.categoryName),
                    description = networkExpense.description
                )
            }
            expenses.forEach {
                queries.insert(it.amount, it.category.name, it.description)
            }
            expenses

        } else {
            //de nuestra instancia queries vamos a ejecutar el metodo selectAll y usando executeAsList que es un metodo de sqldelight
            //lo trasnformamos a una lista de expenseEntity
            //para poder trasnformar nuestra lista de expenseEntity usamos map y retornamos un expense
            queries.selectAll().executeAsList().map {
                Expense(
                    id = it.id,
                    amount = it.amount,
                    //para buscar la categoria usamos el metodo valueOf y le pasamos como parametro el nombre de la categoria
                    category = ExpenseCategory.valueOf(it.categoryName),
                    description = it.description
                )
            }
        }
    }

    override suspend fun addExpense(expense: Expense) {
        //para realizar querys de insert update es necesario realizar transactiones ya que los insert update
        //son atomicos y solo debe de realizarce uno a la vez ya que si se realiza varios a la vez puede generar inconcistencias
        queries.transaction {
            queries.insert(
                amount = expense.amount,
                categoryName = expense.category.name,
                description = expense.description

            )
        }
        //Metodo post => colocamos la url de nuestra api
        //y colocamos los valores dentro de las llaves
        //el contentType va a ser de tipo json ya que esto es la data que va a recibir
        //usamos setBody y le pasamos nuestra data class NetworkExpense
        //que ya esta serealizado a json
        httpClient.post("$BASE_URL/expenses") {
            contentType(ContentType.Application.Json)
            setBody(
                NetworkExpense(
                    amount = expense.amount,
                    categoryName = expense.category.name,
                    description = expense.description
                )
            )
        }
//        expenseManager.addNewExpense(expense)
    }

    override suspend fun editExpense(expense: Expense) {
        queries.transaction {
            queries.update(
                id = expense.id,
                amount = expense.amount,
                categoryName = expense.category.name,
                description = expense.description

            )
        }
        httpClient.put("$BASE_URL/expenses/${expense.id}") {
            contentType(ContentType.Application.Json)
            setBody(
                NetworkExpense(
                    //quitar y volver a probar
                    id = expense.id,
                    amount = expense.amount,
                    categoryName = expense.category.name,
                    description = expense.description
                )
            )
        }
    }

    override fun getCategories(): List<ExpenseCategory> {
        val listaCategorias = queries.selectCategories().executeAsList().map {
            ExpenseCategory.valueOf(it)
        }
        return listaCategorias
    }

    override suspend fun deleteExpense(id: Long) {
        httpClient.delete("$BASE_URL/expenses/${id}")
        queries.transaction {
            queries.delete(
                id = id
            )
        }
//        return queries.selectAll().executeAsList().map {
//            Expense(
//                id = it.id,
//                amount = it.amount,
//                //para buscar la categoria usamos el metodo valueOf y le pasamos como parametro el nombre de la categoria
//                category = ExpenseCategory.valueOf(it.categoryName),
//                description = it.description
//            )
//        }
    }

}