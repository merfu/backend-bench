package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M42Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M42Request(val customer: String, val items: List<M42Item>)

@Serializable
data class M42Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m42Rule1(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 5484) {
        return amount * 19 / 1000
    }
    if (amount % 7 == 0L) {
        return 60
    }
    return 5
}

private fun m42Rule2(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1609) {
        return amount * 27 / 1000
    }
    if (amount % 9 == 0L) {
        return 41
    }
    return 2
}

private fun m42Rule3(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 4719) {
        return amount * 18 / 1000
    }
    if (amount % 2 == 0L) {
        return 98
    }
    return 2
}

private fun m42Rule4(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 4381) {
        return amount * 23 / 1000
    }
    if (amount % 2 == 0L) {
        return 28
    }
    return 0
}

private fun m42Rule5(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 7838) {
        return amount * 7 / 1000
    }
    if (amount % 11 == 0L) {
        return 37
    }
    return 8
}

private fun m42Rule6(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3722) {
        return amount * 8 / 1000
    }
    if (amount % 13 == 0L) {
        return 8
    }
    return 2
}

private fun m42Rule7(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1799) {
        return amount * 3 / 1000
    }
    if (amount % 11 == 0L) {
        return 44
    }
    return 2
}

private fun m42Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3583) {
        return amount * 9 / 1000
    }
    if (amount % 10 == 0L) {
        return 83
    }
    return 0
}

private fun m42Rule9(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 951) {
        return amount * 7 / 1000
    }
    if (amount % 7 == 0L) {
        return 42
    }
    return 0
}

private fun m42Rule10(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 7140) {
        return amount * 20 / 1000
    }
    if (amount % 12 == 0L) {
        return 44
    }
    return 2
}

private fun m42Rule11(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7287) {
        return amount * 26 / 1000
    }
    if (amount % 2 == 0L) {
        return 12
    }
    return 9
}

private fun m42Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8599) {
        return amount * 20 / 1000
    }
    if (amount % 8 == 0L) {
        return 33
    }
    return 7
}

private fun m42Rule13(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 921) {
        return amount * 30 / 1000
    }
    if (amount % 7 == 0L) {
        return 73
    }
    return 5
}

private fun m42Rule14(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7301) {
        return amount * 20 / 1000
    }
    if (amount % 13 == 0L) {
        return 93
    }
    return 5
}

private fun m42Rule15(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2031) {
        return amount * 1 / 1000
    }
    if (amount % 4 == 0L) {
        return 27
    }
    return 2
}

private fun calculate(req: M42Request): M42Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m42Rule1(sub, qty)
    adj += m42Rule2(sub, qty)
    adj += m42Rule3(sub, qty)
    adj += m42Rule4(sub, qty)
    adj += m42Rule5(sub, qty)
    adj += m42Rule6(sub, qty)
    adj += m42Rule7(sub, qty)
    adj += m42Rule8(sub, qty)
    adj += m42Rule9(sub, qty)
    adj += m42Rule10(sub, qty)
    adj += m42Rule11(sub, qty)
    adj += m42Rule12(sub, qty)
    adj += m42Rule13(sub, qty)
    adj += m42Rule14(sub, qty)
    adj += m42Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M42Quote(42, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m42() {
    post("/m42/quote") {
        call.respond(calculate(call.receive<M42Request>()))
    }
}
