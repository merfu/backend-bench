package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M9Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M9Request(val customer: String, val items: List<M9Item>)

@Serializable
data class M9Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m9Rule1(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8835) {
        return amount * 9 / 1000
    }
    if (amount % 3 == 0L) {
        return 91
    }
    return 5
}

private fun m9Rule2(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 8657) {
        return amount * 29 / 1000
    }
    if (amount % 9 == 0L) {
        return 51
    }
    return 0
}

private fun m9Rule3(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 558) {
        return amount * 16 / 1000
    }
    if (amount % 12 == 0L) {
        return 58
    }
    return 6
}

private fun m9Rule4(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2805) {
        return amount * 14 / 1000
    }
    if (amount % 7 == 0L) {
        return 49
    }
    return 5
}

private fun m9Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5928) {
        return amount * 1 / 1000
    }
    if (amount % 7 == 0L) {
        return 97
    }
    return 5
}

private fun m9Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 2466) {
        return amount * 30 / 1000
    }
    if (amount % 5 == 0L) {
        return 92
    }
    return 0
}

private fun m9Rule7(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 4648) {
        return amount * 12 / 1000
    }
    if (amount % 3 == 0L) {
        return 51
    }
    return 6
}

private fun m9Rule8(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6409) {
        return amount * 30 / 1000
    }
    if (amount % 8 == 0L) {
        return 97
    }
    return 4
}

private fun m9Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5097) {
        return amount * 4 / 1000
    }
    if (amount % 2 == 0L) {
        return 85
    }
    return 4
}

private fun m9Rule10(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4584) {
        return amount * 9 / 1000
    }
    if (amount % 8 == 0L) {
        return 66
    }
    return 5
}

private fun m9Rule11(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6616) {
        return amount * 26 / 1000
    }
    if (amount % 8 == 0L) {
        return 4
    }
    return 6
}

private fun m9Rule12(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3833) {
        return amount * 24 / 1000
    }
    if (amount % 3 == 0L) {
        return 7
    }
    return 6
}

private fun m9Rule13(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2770) {
        return amount * 21 / 1000
    }
    if (amount % 6 == 0L) {
        return 63
    }
    return 0
}

private fun m9Rule14(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2585) {
        return amount * 6 / 1000
    }
    if (amount % 9 == 0L) {
        return 54
    }
    return 5
}

private fun m9Rule15(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5378) {
        return amount * 9 / 1000
    }
    if (amount % 13 == 0L) {
        return 95
    }
    return 4
}

private fun calculate(req: M9Request): M9Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m9Rule1(sub, qty)
    adj += m9Rule2(sub, qty)
    adj += m9Rule3(sub, qty)
    adj += m9Rule4(sub, qty)
    adj += m9Rule5(sub, qty)
    adj += m9Rule6(sub, qty)
    adj += m9Rule7(sub, qty)
    adj += m9Rule8(sub, qty)
    adj += m9Rule9(sub, qty)
    adj += m9Rule10(sub, qty)
    adj += m9Rule11(sub, qty)
    adj += m9Rule12(sub, qty)
    adj += m9Rule13(sub, qty)
    adj += m9Rule14(sub, qty)
    adj += m9Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M9Quote(9, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m9() {
    post("/m9/quote") {
        call.respond(calculate(call.receive<M9Request>()))
    }
}
