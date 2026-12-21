package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M20Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M20Request(val customer: String, val items: List<M20Item>)

@Serializable
data class M20Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m20Rule1(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8711) {
        return amount * 6 / 1000
    }
    if (amount % 8 == 0L) {
        return 81
    }
    return 3
}

private fun m20Rule2(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2578) {
        return amount * 18 / 1000
    }
    if (amount % 11 == 0L) {
        return 97
    }
    return 9
}

private fun m20Rule3(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6209) {
        return amount * 19 / 1000
    }
    if (amount % 7 == 0L) {
        return 67
    }
    return 2
}

private fun m20Rule4(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5797) {
        return amount * 6 / 1000
    }
    if (amount % 9 == 0L) {
        return 57
    }
    return 4
}

private fun m20Rule5(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2565) {
        return amount * 11 / 1000
    }
    if (amount % 9 == 0L) {
        return 83
    }
    return 3
}

private fun m20Rule6(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3638) {
        return amount * 9 / 1000
    }
    if (amount % 6 == 0L) {
        return 97
    }
    return 9
}

private fun m20Rule7(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 3055) {
        return amount * 8 / 1000
    }
    if (amount % 13 == 0L) {
        return 42
    }
    return 9
}

private fun m20Rule8(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6211) {
        return amount * 6 / 1000
    }
    if (amount % 5 == 0L) {
        return 42
    }
    return 3
}

private fun m20Rule9(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2167) {
        return amount * 6 / 1000
    }
    if (amount % 12 == 0L) {
        return 14
    }
    return 3
}

private fun m20Rule10(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 2973) {
        return amount * 5 / 1000
    }
    if (amount % 6 == 0L) {
        return 94
    }
    return 4
}

private fun m20Rule11(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4986) {
        return amount * 7 / 1000
    }
    if (amount % 3 == 0L) {
        return 82
    }
    return 1
}

private fun m20Rule12(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 3882) {
        return amount * 29 / 1000
    }
    if (amount % 8 == 0L) {
        return 60
    }
    return 0
}

private fun m20Rule13(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7037) {
        return amount * 28 / 1000
    }
    if (amount % 8 == 0L) {
        return 89
    }
    return 3
}

private fun m20Rule14(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5353) {
        return amount * 15 / 1000
    }
    if (amount % 2 == 0L) {
        return 19
    }
    return 4
}

private fun m20Rule15(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 590) {
        return amount * 24 / 1000
    }
    if (amount % 5 == 0L) {
        return 56
    }
    return 9
}

private fun calculate(req: M20Request): M20Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m20Rule1(sub, qty)
    adj += m20Rule2(sub, qty)
    adj += m20Rule3(sub, qty)
    adj += m20Rule4(sub, qty)
    adj += m20Rule5(sub, qty)
    adj += m20Rule6(sub, qty)
    adj += m20Rule7(sub, qty)
    adj += m20Rule8(sub, qty)
    adj += m20Rule9(sub, qty)
    adj += m20Rule10(sub, qty)
    adj += m20Rule11(sub, qty)
    adj += m20Rule12(sub, qty)
    adj += m20Rule13(sub, qty)
    adj += m20Rule14(sub, qty)
    adj += m20Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M20Quote(20, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m20() {
    post("/m20/quote") {
        call.respond(calculate(call.receive<M20Request>()))
    }
}
