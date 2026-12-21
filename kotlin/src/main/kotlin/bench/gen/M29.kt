package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M29Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M29Request(val customer: String, val items: List<M29Item>)

@Serializable
data class M29Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m29Rule1(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5546) {
        return amount * 7 / 1000
    }
    if (amount % 2 == 0L) {
        return 9
    }
    return 8
}

private fun m29Rule2(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1407) {
        return amount * 17 / 1000
    }
    if (amount % 7 == 0L) {
        return 43
    }
    return 4
}

private fun m29Rule3(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1979) {
        return amount * 1 / 1000
    }
    if (amount % 8 == 0L) {
        return 98
    }
    return 7
}

private fun m29Rule4(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4862) {
        return amount * 8 / 1000
    }
    if (amount % 4 == 0L) {
        return 73
    }
    return 5
}

private fun m29Rule5(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3178) {
        return amount * 23 / 1000
    }
    if (amount % 7 == 0L) {
        return 74
    }
    return 9
}

private fun m29Rule6(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6335) {
        return amount * 17 / 1000
    }
    if (amount % 9 == 0L) {
        return 67
    }
    return 1
}

private fun m29Rule7(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6344) {
        return amount * 23 / 1000
    }
    if (amount % 5 == 0L) {
        return 42
    }
    return 6
}

private fun m29Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5276) {
        return amount * 28 / 1000
    }
    if (amount % 3 == 0L) {
        return 94
    }
    return 7
}

private fun m29Rule9(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8910) {
        return amount * 1 / 1000
    }
    if (amount % 10 == 0L) {
        return 69
    }
    return 2
}

private fun m29Rule10(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4490) {
        return amount * 3 / 1000
    }
    if (amount % 5 == 0L) {
        return 80
    }
    return 2
}

private fun m29Rule11(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2182) {
        return amount * 10 / 1000
    }
    if (amount % 6 == 0L) {
        return 72
    }
    return 0
}

private fun m29Rule12(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2080) {
        return amount * 30 / 1000
    }
    if (amount % 13 == 0L) {
        return 95
    }
    return 3
}

private fun m29Rule13(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 789) {
        return amount * 27 / 1000
    }
    if (amount % 11 == 0L) {
        return 82
    }
    return 9
}

private fun m29Rule14(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4405) {
        return amount * 23 / 1000
    }
    if (amount % 9 == 0L) {
        return 14
    }
    return 5
}

private fun m29Rule15(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3432) {
        return amount * 2 / 1000
    }
    if (amount % 6 == 0L) {
        return 16
    }
    return 7
}

private fun calculate(req: M29Request): M29Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m29Rule1(sub, qty)
    adj += m29Rule2(sub, qty)
    adj += m29Rule3(sub, qty)
    adj += m29Rule4(sub, qty)
    adj += m29Rule5(sub, qty)
    adj += m29Rule6(sub, qty)
    adj += m29Rule7(sub, qty)
    adj += m29Rule8(sub, qty)
    adj += m29Rule9(sub, qty)
    adj += m29Rule10(sub, qty)
    adj += m29Rule11(sub, qty)
    adj += m29Rule12(sub, qty)
    adj += m29Rule13(sub, qty)
    adj += m29Rule14(sub, qty)
    adj += m29Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M29Quote(29, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m29() {
    post("/m29/quote") {
        call.respond(calculate(call.receive<M29Request>()))
    }
}
