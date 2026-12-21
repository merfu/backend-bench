package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M10Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M10Request(val customer: String, val items: List<M10Item>)

@Serializable
data class M10Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m10Rule1(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4410) {
        return amount * 10 / 1000
    }
    if (amount % 9 == 0L) {
        return 72
    }
    return 6
}

private fun m10Rule2(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3241) {
        return amount * 21 / 1000
    }
    if (amount % 4 == 0L) {
        return 10
    }
    return 3
}

private fun m10Rule3(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8644) {
        return amount * 18 / 1000
    }
    if (amount % 5 == 0L) {
        return 58
    }
    return 5
}

private fun m10Rule4(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 7502) {
        return amount * 5 / 1000
    }
    if (amount % 10 == 0L) {
        return 25
    }
    return 3
}

private fun m10Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3362) {
        return amount * 11 / 1000
    }
    if (amount % 10 == 0L) {
        return 12
    }
    return 5
}

private fun m10Rule6(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6534) {
        return amount * 9 / 1000
    }
    if (amount % 11 == 0L) {
        return 26
    }
    return 0
}

private fun m10Rule7(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 6772) {
        return amount * 14 / 1000
    }
    if (amount % 13 == 0L) {
        return 68
    }
    return 3
}

private fun m10Rule8(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4927) {
        return amount * 11 / 1000
    }
    if (amount % 2 == 0L) {
        return 64
    }
    return 4
}

private fun m10Rule9(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2562) {
        return amount * 22 / 1000
    }
    if (amount % 10 == 0L) {
        return 68
    }
    return 3
}

private fun m10Rule10(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 4940) {
        return amount * 29 / 1000
    }
    if (amount % 5 == 0L) {
        return 50
    }
    return 6
}

private fun m10Rule11(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 7575) {
        return amount * 10 / 1000
    }
    if (amount % 2 == 0L) {
        return 17
    }
    return 0
}

private fun m10Rule12(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 8254) {
        return amount * 19 / 1000
    }
    if (amount % 9 == 0L) {
        return 1
    }
    return 1
}

private fun m10Rule13(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 8170) {
        return amount * 15 / 1000
    }
    if (amount % 5 == 0L) {
        return 14
    }
    return 3
}

private fun m10Rule14(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2991) {
        return amount * 17 / 1000
    }
    if (amount % 12 == 0L) {
        return 14
    }
    return 7
}

private fun m10Rule15(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1147) {
        return amount * 1 / 1000
    }
    if (amount % 4 == 0L) {
        return 30
    }
    return 9
}

private fun calculate(req: M10Request): M10Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m10Rule1(sub, qty)
    adj += m10Rule2(sub, qty)
    adj += m10Rule3(sub, qty)
    adj += m10Rule4(sub, qty)
    adj += m10Rule5(sub, qty)
    adj += m10Rule6(sub, qty)
    adj += m10Rule7(sub, qty)
    adj += m10Rule8(sub, qty)
    adj += m10Rule9(sub, qty)
    adj += m10Rule10(sub, qty)
    adj += m10Rule11(sub, qty)
    adj += m10Rule12(sub, qty)
    adj += m10Rule13(sub, qty)
    adj += m10Rule14(sub, qty)
    adj += m10Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M10Quote(10, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m10() {
    post("/m10/quote") {
        call.respond(calculate(call.receive<M10Request>()))
    }
}
