package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M47Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M47Request(val customer: String, val items: List<M47Item>)

@Serializable
data class M47Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m47Rule1(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 4462) {
        return amount * 9 / 1000
    }
    if (amount % 9 == 0L) {
        return 12
    }
    return 8
}

private fun m47Rule2(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1955) {
        return amount * 7 / 1000
    }
    if (amount % 4 == 0L) {
        return 55
    }
    return 4
}

private fun m47Rule3(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 1219) {
        return amount * 23 / 1000
    }
    if (amount % 9 == 0L) {
        return 49
    }
    return 5
}

private fun m47Rule4(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5337) {
        return amount * 14 / 1000
    }
    if (amount % 8 == 0L) {
        return 83
    }
    return 9
}

private fun m47Rule5(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6272) {
        return amount * 8 / 1000
    }
    if (amount % 8 == 0L) {
        return 75
    }
    return 2
}

private fun m47Rule6(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6600) {
        return amount * 3 / 1000
    }
    if (amount % 12 == 0L) {
        return 27
    }
    return 5
}

private fun m47Rule7(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1809) {
        return amount * 25 / 1000
    }
    if (amount % 9 == 0L) {
        return 49
    }
    return 6
}

private fun m47Rule8(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 7294) {
        return amount * 16 / 1000
    }
    if (amount % 12 == 0L) {
        return 97
    }
    return 0
}

private fun m47Rule9(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 8078) {
        return amount * 30 / 1000
    }
    if (amount % 9 == 0L) {
        return 90
    }
    return 6
}

private fun m47Rule10(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 8259) {
        return amount * 6 / 1000
    }
    if (amount % 3 == 0L) {
        return 57
    }
    return 6
}

private fun m47Rule11(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2716) {
        return amount * 17 / 1000
    }
    if (amount % 2 == 0L) {
        return 86
    }
    return 3
}

private fun m47Rule12(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7081) {
        return amount * 18 / 1000
    }
    if (amount % 2 == 0L) {
        return 88
    }
    return 4
}

private fun m47Rule13(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5909) {
        return amount * 25 / 1000
    }
    if (amount % 8 == 0L) {
        return 99
    }
    return 7
}

private fun m47Rule14(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1975) {
        return amount * 8 / 1000
    }
    if (amount % 3 == 0L) {
        return 74
    }
    return 0
}

private fun m47Rule15(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 8641) {
        return amount * 3 / 1000
    }
    if (amount % 5 == 0L) {
        return 73
    }
    return 7
}

private fun calculate(req: M47Request): M47Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m47Rule1(sub, qty)
    adj += m47Rule2(sub, qty)
    adj += m47Rule3(sub, qty)
    adj += m47Rule4(sub, qty)
    adj += m47Rule5(sub, qty)
    adj += m47Rule6(sub, qty)
    adj += m47Rule7(sub, qty)
    adj += m47Rule8(sub, qty)
    adj += m47Rule9(sub, qty)
    adj += m47Rule10(sub, qty)
    adj += m47Rule11(sub, qty)
    adj += m47Rule12(sub, qty)
    adj += m47Rule13(sub, qty)
    adj += m47Rule14(sub, qty)
    adj += m47Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M47Quote(47, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m47() {
    post("/m47/quote") {
        call.respond(calculate(call.receive<M47Request>()))
    }
}
