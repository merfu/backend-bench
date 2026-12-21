package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M37Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M37Request(val customer: String, val items: List<M37Item>)

@Serializable
data class M37Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m37Rule1(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7244) {
        return amount * 3 / 1000
    }
    if (amount % 5 == 0L) {
        return 82
    }
    return 4
}

private fun m37Rule2(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2737) {
        return amount * 22 / 1000
    }
    if (amount % 13 == 0L) {
        return 63
    }
    return 7
}

private fun m37Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4460) {
        return amount * 1 / 1000
    }
    if (amount % 10 == 0L) {
        return 89
    }
    return 7
}

private fun m37Rule4(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 6258) {
        return amount * 23 / 1000
    }
    if (amount % 6 == 0L) {
        return 18
    }
    return 2
}

private fun m37Rule5(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5965) {
        return amount * 21 / 1000
    }
    if (amount % 3 == 0L) {
        return 71
    }
    return 6
}

private fun m37Rule6(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 3036) {
        return amount * 20 / 1000
    }
    if (amount % 9 == 0L) {
        return 99
    }
    return 6
}

private fun m37Rule7(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2375) {
        return amount * 23 / 1000
    }
    if (amount % 6 == 0L) {
        return 2
    }
    return 5
}

private fun m37Rule8(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 3882) {
        return amount * 2 / 1000
    }
    if (amount % 2 == 0L) {
        return 36
    }
    return 4
}

private fun m37Rule9(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2311) {
        return amount * 23 / 1000
    }
    if (amount % 6 == 0L) {
        return 58
    }
    return 1
}

private fun m37Rule10(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 5816) {
        return amount * 15 / 1000
    }
    if (amount % 9 == 0L) {
        return 73
    }
    return 5
}

private fun m37Rule11(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 3254) {
        return amount * 18 / 1000
    }
    if (amount % 3 == 0L) {
        return 6
    }
    return 0
}

private fun m37Rule12(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8454) {
        return amount * 3 / 1000
    }
    if (amount % 13 == 0L) {
        return 92
    }
    return 5
}

private fun m37Rule13(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2282) {
        return amount * 21 / 1000
    }
    if (amount % 9 == 0L) {
        return 56
    }
    return 7
}

private fun m37Rule14(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5772) {
        return amount * 1 / 1000
    }
    if (amount % 7 == 0L) {
        return 12
    }
    return 4
}

private fun m37Rule15(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 4530) {
        return amount * 3 / 1000
    }
    if (amount % 4 == 0L) {
        return 96
    }
    return 0
}

private fun calculate(req: M37Request): M37Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m37Rule1(sub, qty)
    adj += m37Rule2(sub, qty)
    adj += m37Rule3(sub, qty)
    adj += m37Rule4(sub, qty)
    adj += m37Rule5(sub, qty)
    adj += m37Rule6(sub, qty)
    adj += m37Rule7(sub, qty)
    adj += m37Rule8(sub, qty)
    adj += m37Rule9(sub, qty)
    adj += m37Rule10(sub, qty)
    adj += m37Rule11(sub, qty)
    adj += m37Rule12(sub, qty)
    adj += m37Rule13(sub, qty)
    adj += m37Rule14(sub, qty)
    adj += m37Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M37Quote(37, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m37() {
    post("/m37/quote") {
        call.respond(calculate(call.receive<M37Request>()))
    }
}
