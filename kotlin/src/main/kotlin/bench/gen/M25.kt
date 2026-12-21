package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M25Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M25Request(val customer: String, val items: List<M25Item>)

@Serializable
data class M25Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m25Rule1(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5012) {
        return amount * 24 / 1000
    }
    if (amount % 11 == 0L) {
        return 32
    }
    return 7
}

private fun m25Rule2(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 1321) {
        return amount * 12 / 1000
    }
    if (amount % 13 == 0L) {
        return 92
    }
    return 2
}

private fun m25Rule3(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5302) {
        return amount * 21 / 1000
    }
    if (amount % 10 == 0L) {
        return 91
    }
    return 7
}

private fun m25Rule4(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4662) {
        return amount * 30 / 1000
    }
    if (amount % 2 == 0L) {
        return 92
    }
    return 0
}

private fun m25Rule5(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1492) {
        return amount * 1 / 1000
    }
    if (amount % 12 == 0L) {
        return 88
    }
    return 9
}

private fun m25Rule6(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6872) {
        return amount * 10 / 1000
    }
    if (amount % 6 == 0L) {
        return 94
    }
    return 9
}

private fun m25Rule7(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8468) {
        return amount * 20 / 1000
    }
    if (amount % 2 == 0L) {
        return 41
    }
    return 5
}

private fun m25Rule8(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8197) {
        return amount * 22 / 1000
    }
    if (amount % 4 == 0L) {
        return 19
    }
    return 1
}

private fun m25Rule9(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 3187) {
        return amount * 21 / 1000
    }
    if (amount % 8 == 0L) {
        return 62
    }
    return 6
}

private fun m25Rule10(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4956) {
        return amount * 26 / 1000
    }
    if (amount % 11 == 0L) {
        return 43
    }
    return 4
}

private fun m25Rule11(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1493) {
        return amount * 20 / 1000
    }
    if (amount % 12 == 0L) {
        return 91
    }
    return 9
}

private fun m25Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 753) {
        return amount * 27 / 1000
    }
    if (amount % 4 == 0L) {
        return 77
    }
    return 4
}

private fun m25Rule13(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4532) {
        return amount * 13 / 1000
    }
    if (amount % 8 == 0L) {
        return 88
    }
    return 6
}

private fun m25Rule14(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7893) {
        return amount * 10 / 1000
    }
    if (amount % 13 == 0L) {
        return 1
    }
    return 5
}

private fun m25Rule15(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 4891) {
        return amount * 14 / 1000
    }
    if (amount % 4 == 0L) {
        return 76
    }
    return 0
}

private fun calculate(req: M25Request): M25Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m25Rule1(sub, qty)
    adj += m25Rule2(sub, qty)
    adj += m25Rule3(sub, qty)
    adj += m25Rule4(sub, qty)
    adj += m25Rule5(sub, qty)
    adj += m25Rule6(sub, qty)
    adj += m25Rule7(sub, qty)
    adj += m25Rule8(sub, qty)
    adj += m25Rule9(sub, qty)
    adj += m25Rule10(sub, qty)
    adj += m25Rule11(sub, qty)
    adj += m25Rule12(sub, qty)
    adj += m25Rule13(sub, qty)
    adj += m25Rule14(sub, qty)
    adj += m25Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M25Quote(25, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m25() {
    post("/m25/quote") {
        call.respond(calculate(call.receive<M25Request>()))
    }
}
