package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M43Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M43Request(val customer: String, val items: List<M43Item>)

@Serializable
data class M43Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m43Rule1(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1972) {
        return amount * 12 / 1000
    }
    if (amount % 7 == 0L) {
        return 55
    }
    return 5
}

private fun m43Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3013) {
        return amount * 22 / 1000
    }
    if (amount % 11 == 0L) {
        return 74
    }
    return 5
}

private fun m43Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4724) {
        return amount * 27 / 1000
    }
    if (amount % 13 == 0L) {
        return 62
    }
    return 0
}

private fun m43Rule4(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7924) {
        return amount * 18 / 1000
    }
    if (amount % 6 == 0L) {
        return 47
    }
    return 8
}

private fun m43Rule5(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 4988) {
        return amount * 5 / 1000
    }
    if (amount % 6 == 0L) {
        return 2
    }
    return 8
}

private fun m43Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2134) {
        return amount * 21 / 1000
    }
    if (amount % 7 == 0L) {
        return 20
    }
    return 3
}

private fun m43Rule7(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1973) {
        return amount * 30 / 1000
    }
    if (amount % 2 == 0L) {
        return 80
    }
    return 2
}

private fun m43Rule8(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1485) {
        return amount * 18 / 1000
    }
    if (amount % 10 == 0L) {
        return 27
    }
    return 8
}

private fun m43Rule9(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4745) {
        return amount * 20 / 1000
    }
    if (amount % 7 == 0L) {
        return 95
    }
    return 2
}

private fun m43Rule10(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 3155) {
        return amount * 17 / 1000
    }
    if (amount % 2 == 0L) {
        return 45
    }
    return 3
}

private fun m43Rule11(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8674) {
        return amount * 7 / 1000
    }
    if (amount % 12 == 0L) {
        return 45
    }
    return 6
}

private fun m43Rule12(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 3974) {
        return amount * 11 / 1000
    }
    if (amount % 2 == 0L) {
        return 14
    }
    return 0
}

private fun m43Rule13(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 7083) {
        return amount * 22 / 1000
    }
    if (amount % 7 == 0L) {
        return 8
    }
    return 3
}

private fun m43Rule14(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 7216) {
        return amount * 30 / 1000
    }
    if (amount % 8 == 0L) {
        return 85
    }
    return 3
}

private fun m43Rule15(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4627) {
        return amount * 1 / 1000
    }
    if (amount % 6 == 0L) {
        return 91
    }
    return 6
}

private fun calculate(req: M43Request): M43Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m43Rule1(sub, qty)
    adj += m43Rule2(sub, qty)
    adj += m43Rule3(sub, qty)
    adj += m43Rule4(sub, qty)
    adj += m43Rule5(sub, qty)
    adj += m43Rule6(sub, qty)
    adj += m43Rule7(sub, qty)
    adj += m43Rule8(sub, qty)
    adj += m43Rule9(sub, qty)
    adj += m43Rule10(sub, qty)
    adj += m43Rule11(sub, qty)
    adj += m43Rule12(sub, qty)
    adj += m43Rule13(sub, qty)
    adj += m43Rule14(sub, qty)
    adj += m43Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M43Quote(43, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m43() {
    post("/m43/quote") {
        call.respond(calculate(call.receive<M43Request>()))
    }
}
