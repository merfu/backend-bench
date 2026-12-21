package bench

import bench.gen.modules
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.cio.endpoint
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation as ClientJson
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation as ServerJson

@Serializable
data class Order(val customer: String, val category: String, val status: String, @SerialName("amount_cents") val amountCents: Long)

@Serializable
data class Page(val orders: List<Order>)

@Serializable
data class Customer(val customer: String, @SerialName("total_cents") val totalCents: Long)

@Serializable
data class Report(
    val orders: Int,
    @SerialName("total_cents") val totalCents: Long,
    @SerialName("by_category") val byCategory: Map<String, Long>,
    @SerialName("by_status") val byStatus: Map<String, Int>,
    @SerialName("top_customers") val topCustomers: List<Customer>,
    @SerialName("p95_amount_cents") val p95: Long,
)

fun analyze(pages: List<Page>): Report {
    val byCategory = HashMap<String, Long>()
    val byStatus = HashMap<String, Int>()
    val customers = HashMap<String, Long>()
    val amounts = LongArray(pages.sumOf { it.orders.size })
    var total = 0L
    var n = 0
    for (page in pages) {
        for (o in page.orders) {
            total += o.amountCents
            amounts[n++] = o.amountCents
            byCategory.merge(o.category, o.amountCents, Long::plus)
            byStatus.merge(o.status, 1, Int::plus)
            customers.merge(o.customer, o.amountCents, Long::plus)
        }
    }
    val top = customers.map { Customer(it.key, it.value) }
        .sortedWith(compareByDescending<Customer> { it.totalCents }.thenBy { it.customer })
        .take(5)
    amounts.sort()
    return Report(n, total, byCategory, byStatus, top, if (n > 0) amounts[(n * 95 + 99) / 100 - 1] else 0)
}

fun main() {
    val upstream = System.getenv("UPSTREAM_URL") ?: "http://localhost:9000"
    val client = HttpClient(CIO) {
        engine {
            maxConnectionsCount = 400
            endpoint { maxConnectionsPerRoute = 400 }
        }
        install(ClientJson) { json(Json { ignoreUnknownKeys = true }) }
    }
    embeddedServer(Netty, port = System.getenv("PORT")?.toInt() ?: 8080, host = "0.0.0.0") {
        install(ServerJson) { json() }
        routing {
            get("/health") { call.respondText("ok") }
            get("/report") {
                val pages = coroutineScope {
                    (1..10).map { p -> async { client.get("$upstream/orders?page=$p").body<Page>() } }.awaitAll()
                }
                call.respond(analyze(pages))
            }
            modules()
        }
    }.start(wait = true)
}
