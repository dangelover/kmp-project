package di

import com.expenseApp.db.Database
import data.ExpenseRepoImpl
import data.ExpensesManager
import domain.ExpenseRepository
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import org.koin.core.module.dsl.createdAtStart
import org.koin.core.module.dsl.withOptions
import org.koin.dsl.module
import presentacion.ExpensesViewModel
//agregamos un parametro a nuestro modulo para el database
fun appModule(appDatabase: Database) = module {
    //Single para el http client
    single<HttpClient> { HttpClient { install(ContentNegotiation) {json()} } }
    //para crear la instancia de ExpenseManager usamos single
    //y le dice a koin que sera un singleton
    //esto significa que cada vez que se solicite ExpensesManager usando get y otra inyeccion
    //se reutilizara la misma instancia que creamos
    //ahora usamos el metodo withOptions para indicar que se debe de crear esta instancia cuando koin
    //se inicialice
    single { ExpensesManager }.withOptions { createdAtStart() }
    //primero declaramos a ExpenseRepository como un singleton y especificamos que en cualquier lugar
    //que se requiera de un objeto de tipo ExpenseRepository se usara esta configuracion
    //vamos a crear una instancia para ExpenseRepoImpl que es la implementacion concreta de ExpenseRepository
    //y usamos get para obtener cualquier dependencia necesarioa para ExpenseRepoImpl que en esto es el
    //ExpensesManager
//    single<ExpenseRepository> { ExpenseRepoImpl(get(), appDatabase) }
    single<ExpenseRepository> { ExpenseRepoImpl( appDatabase, get()) }
    //factory nos permite declarar una nueva instancia de ExpensesViewModel cada vez que se solicite
    factory { ExpensesViewModel(get()) }
}