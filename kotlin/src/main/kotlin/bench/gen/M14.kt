package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M14Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M14Request(val customer: String, val items: List<M14Item>)

@Serializable
data class M14Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m14Rule1(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 603) {
        return amount * 4 / 1000
    }
    if (amount % 12 == 0L) {
        return 77
    }
    return 9
}

private fun m14Rule2(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 4065) {
        return amount * 2 / 1000
    }
    if (amount % 7 == 0L) {
        return 44
    }
    return 2
}

private fun m14Rule3(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3841) {
        return amount * 9 / 1000
    }
    if (amount % 2 == 0L) {
        return 77
    }
    return 3
}

private fun m14Rule4(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5861) {
        return amount * 14 / 1000
    }
    if (amount % 12 == 0L) {
        return 48
    }
    return 2
}

private fun m14Rule5(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1776) {
        return amount * 7 / 1000
    }
    if (amount % 2 == 0L) {
        return 64
    }
    return 8
}

private fun m14Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1536) {
        return amount * 14 / 1000
    }
    if (amount % 3 == 0L) {
        return 51
    }
    return 8
}

private fun m14Rule7(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 1993) {
        return amount * 21 / 1000
    }
    if (amount % 4 == 0L) {
        return 51
    }
    return 4
}

private fun m14Rule8(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 5141) {
        return amount * 22 / 1000
    }
    if (amount % 6 == 0L) {
        return 54
    }
    return 0
}

private fun m14Rule9(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6352) {
        return amount * 14 / 1000
    }
    if (amount % 8 == 0L) {
        return 3
    }
    return 5
}

private fun m14Rule10(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6901) {
        return amount * 24 / 1000
    }
    if (amount % 8 == 0L) {
        return 27
    }
    return 0
}

private fun m14Rule11(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 3065) {
        return amount * 14 / 1000
    }
    if (amount % 3 == 0L) {
        return 12
    }
    return 6
}

private fun m14Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8051) {
        return amount * 25 / 1000
    }
    if (amount % 4 == 0L) {
        return 17
    }
    return 0
}

private fun m14Rule13(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2834) {
        return amount * 21 / 1000
    }
    if (amount % 8 == 0L) {
        return 12
    }
    return 9
}

private fun m14Rule14(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8765) {
        return amount * 6 / 1000
    }
    if (amount % 4 == 0L) {
        return 45
    }
    return 4
}

private fun m14Rule15(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 3314) {
        return amount * 30 / 1000
    }
    if (amount % 3 == 0L) {
        return 14
    }
    return 6
}

private fun calculate(req: M14Request): M14Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m14Rule1(sub, qty)
    adj += m14Rule2(sub, qty)
    adj += m14Rule3(sub, qty)
    adj += m14Rule4(sub, qty)
    adj += m14Rule5(sub, qty)
    adj += m14Rule6(sub, qty)
    adj += m14Rule7(sub, qty)
    adj += m14Rule8(sub, qty)
    adj += m14Rule9(sub, qty)
    adj += m14Rule10(sub, qty)
    adj += m14Rule11(sub, qty)
    adj += m14Rule12(sub, qty)
    adj += m14Rule13(sub, qty)
    adj += m14Rule14(sub, qty)
    adj += m14Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M14Quote(14, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m14() {
    post("/m14/quote") {
        call.respond(calculate(call.receive<M14Request>()))
    }
}
