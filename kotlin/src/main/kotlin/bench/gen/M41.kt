package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M41Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M41Request(val customer: String, val items: List<M41Item>)

@Serializable
data class M41Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m41Rule1(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3963) {
        return amount * 6 / 1000
    }
    if (amount % 7 == 0L) {
        return 94
    }
    return 7
}

private fun m41Rule2(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8174) {
        return amount * 13 / 1000
    }
    if (amount % 7 == 0L) {
        return 41
    }
    return 0
}

private fun m41Rule3(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8420) {
        return amount * 11 / 1000
    }
    if (amount % 5 == 0L) {
        return 3
    }
    return 3
}

private fun m41Rule4(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1243) {
        return amount * 21 / 1000
    }
    if (amount % 4 == 0L) {
        return 94
    }
    return 2
}

private fun m41Rule5(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6798) {
        return amount * 9 / 1000
    }
    if (amount % 3 == 0L) {
        return 65
    }
    return 4
}

private fun m41Rule6(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2778) {
        return amount * 23 / 1000
    }
    if (amount % 2 == 0L) {
        return 72
    }
    return 1
}

private fun m41Rule7(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7483) {
        return amount * 21 / 1000
    }
    if (amount % 11 == 0L) {
        return 82
    }
    return 1
}

private fun m41Rule8(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 5113) {
        return amount * 26 / 1000
    }
    if (amount % 5 == 0L) {
        return 19
    }
    return 1
}

private fun m41Rule9(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6095) {
        return amount * 24 / 1000
    }
    if (amount % 7 == 0L) {
        return 66
    }
    return 3
}

private fun m41Rule10(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7151) {
        return amount * 11 / 1000
    }
    if (amount % 2 == 0L) {
        return 91
    }
    return 5
}

private fun m41Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8388) {
        return amount * 17 / 1000
    }
    if (amount % 7 == 0L) {
        return 32
    }
    return 3
}

private fun m41Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2970) {
        return amount * 5 / 1000
    }
    if (amount % 5 == 0L) {
        return 1
    }
    return 7
}

private fun m41Rule13(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 7799) {
        return amount * 13 / 1000
    }
    if (amount % 11 == 0L) {
        return 99
    }
    return 4
}

private fun m41Rule14(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 1586) {
        return amount * 5 / 1000
    }
    if (amount % 6 == 0L) {
        return 93
    }
    return 4
}

private fun m41Rule15(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6078) {
        return amount * 3 / 1000
    }
    if (amount % 5 == 0L) {
        return 75
    }
    return 1
}

private fun calculate(req: M41Request): M41Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m41Rule1(sub, qty)
    adj += m41Rule2(sub, qty)
    adj += m41Rule3(sub, qty)
    adj += m41Rule4(sub, qty)
    adj += m41Rule5(sub, qty)
    adj += m41Rule6(sub, qty)
    adj += m41Rule7(sub, qty)
    adj += m41Rule8(sub, qty)
    adj += m41Rule9(sub, qty)
    adj += m41Rule10(sub, qty)
    adj += m41Rule11(sub, qty)
    adj += m41Rule12(sub, qty)
    adj += m41Rule13(sub, qty)
    adj += m41Rule14(sub, qty)
    adj += m41Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M41Quote(41, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m41() {
    post("/m41/quote") {
        call.respond(calculate(call.receive<M41Request>()))
    }
}
