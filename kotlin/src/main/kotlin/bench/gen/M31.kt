package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M31Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M31Request(val customer: String, val items: List<M31Item>)

@Serializable
data class M31Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m31Rule1(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 8917) {
        return amount * 29 / 1000
    }
    if (amount % 6 == 0L) {
        return 11
    }
    return 7
}

private fun m31Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2931) {
        return amount * 15 / 1000
    }
    if (amount % 3 == 0L) {
        return 66
    }
    return 2
}

private fun m31Rule3(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7160) {
        return amount * 19 / 1000
    }
    if (amount % 6 == 0L) {
        return 36
    }
    return 3
}

private fun m31Rule4(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5204) {
        return amount * 27 / 1000
    }
    if (amount % 9 == 0L) {
        return 79
    }
    return 9
}

private fun m31Rule5(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6834) {
        return amount * 7 / 1000
    }
    if (amount % 10 == 0L) {
        return 91
    }
    return 5
}

private fun m31Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5475) {
        return amount * 20 / 1000
    }
    if (amount % 9 == 0L) {
        return 61
    }
    return 4
}

private fun m31Rule7(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4469) {
        return amount * 11 / 1000
    }
    if (amount % 5 == 0L) {
        return 25
    }
    return 8
}

private fun m31Rule8(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6777) {
        return amount * 19 / 1000
    }
    if (amount % 8 == 0L) {
        return 2
    }
    return 5
}

private fun m31Rule9(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4408) {
        return amount * 11 / 1000
    }
    if (amount % 10 == 0L) {
        return 42
    }
    return 7
}

private fun m31Rule10(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5166) {
        return amount * 29 / 1000
    }
    if (amount % 5 == 0L) {
        return 38
    }
    return 0
}

private fun m31Rule11(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3097) {
        return amount * 18 / 1000
    }
    if (amount % 3 == 0L) {
        return 78
    }
    return 5
}

private fun m31Rule12(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1516) {
        return amount * 17 / 1000
    }
    if (amount % 8 == 0L) {
        return 57
    }
    return 5
}

private fun m31Rule13(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 4189) {
        return amount * 22 / 1000
    }
    if (amount % 13 == 0L) {
        return 20
    }
    return 6
}

private fun m31Rule14(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 6274) {
        return amount * 5 / 1000
    }
    if (amount % 12 == 0L) {
        return 26
    }
    return 9
}

private fun m31Rule15(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 8983) {
        return amount * 4 / 1000
    }
    if (amount % 13 == 0L) {
        return 96
    }
    return 7
}

private fun calculate(req: M31Request): M31Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m31Rule1(sub, qty)
    adj += m31Rule2(sub, qty)
    adj += m31Rule3(sub, qty)
    adj += m31Rule4(sub, qty)
    adj += m31Rule5(sub, qty)
    adj += m31Rule6(sub, qty)
    adj += m31Rule7(sub, qty)
    adj += m31Rule8(sub, qty)
    adj += m31Rule9(sub, qty)
    adj += m31Rule10(sub, qty)
    adj += m31Rule11(sub, qty)
    adj += m31Rule12(sub, qty)
    adj += m31Rule13(sub, qty)
    adj += m31Rule14(sub, qty)
    adj += m31Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M31Quote(31, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m31() {
    post("/m31/quote") {
        call.respond(calculate(call.receive<M31Request>()))
    }
}
