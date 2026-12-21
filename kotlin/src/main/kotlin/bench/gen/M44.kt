package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M44Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M44Request(val customer: String, val items: List<M44Item>)

@Serializable
data class M44Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m44Rule1(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4290) {
        return amount * 12 / 1000
    }
    if (amount % 5 == 0L) {
        return 42
    }
    return 6
}

private fun m44Rule2(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5389) {
        return amount * 29 / 1000
    }
    if (amount % 9 == 0L) {
        return 28
    }
    return 9
}

private fun m44Rule3(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8321) {
        return amount * 28 / 1000
    }
    if (amount % 6 == 0L) {
        return 97
    }
    return 2
}

private fun m44Rule4(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5129) {
        return amount * 3 / 1000
    }
    if (amount % 7 == 0L) {
        return 1
    }
    return 7
}

private fun m44Rule5(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 3147) {
        return amount * 11 / 1000
    }
    if (amount % 12 == 0L) {
        return 79
    }
    return 9
}

private fun m44Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 3974) {
        return amount * 19 / 1000
    }
    if (amount % 2 == 0L) {
        return 27
    }
    return 5
}

private fun m44Rule7(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7693) {
        return amount * 6 / 1000
    }
    if (amount % 8 == 0L) {
        return 18
    }
    return 4
}

private fun m44Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2327) {
        return amount * 5 / 1000
    }
    if (amount % 2 == 0L) {
        return 18
    }
    return 4
}

private fun m44Rule9(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8735) {
        return amount * 24 / 1000
    }
    if (amount % 7 == 0L) {
        return 13
    }
    return 2
}

private fun m44Rule10(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 7007) {
        return amount * 3 / 1000
    }
    if (amount % 8 == 0L) {
        return 44
    }
    return 6
}

private fun m44Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 1039) {
        return amount * 19 / 1000
    }
    if (amount % 5 == 0L) {
        return 26
    }
    return 0
}

private fun m44Rule12(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2709) {
        return amount * 17 / 1000
    }
    if (amount % 11 == 0L) {
        return 30
    }
    return 9
}

private fun m44Rule13(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 2218) {
        return amount * 24 / 1000
    }
    if (amount % 2 == 0L) {
        return 7
    }
    return 5
}

private fun m44Rule14(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 2307) {
        return amount * 4 / 1000
    }
    if (amount % 9 == 0L) {
        return 18
    }
    return 8
}

private fun m44Rule15(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 542) {
        return amount * 6 / 1000
    }
    if (amount % 5 == 0L) {
        return 88
    }
    return 8
}

private fun calculate(req: M44Request): M44Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m44Rule1(sub, qty)
    adj += m44Rule2(sub, qty)
    adj += m44Rule3(sub, qty)
    adj += m44Rule4(sub, qty)
    adj += m44Rule5(sub, qty)
    adj += m44Rule6(sub, qty)
    adj += m44Rule7(sub, qty)
    adj += m44Rule8(sub, qty)
    adj += m44Rule9(sub, qty)
    adj += m44Rule10(sub, qty)
    adj += m44Rule11(sub, qty)
    adj += m44Rule12(sub, qty)
    adj += m44Rule13(sub, qty)
    adj += m44Rule14(sub, qty)
    adj += m44Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M44Quote(44, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m44() {
    post("/m44/quote") {
        call.respond(calculate(call.receive<M44Request>()))
    }
}
