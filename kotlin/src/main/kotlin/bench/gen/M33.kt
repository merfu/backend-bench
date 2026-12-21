package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M33Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M33Request(val customer: String, val items: List<M33Item>)

@Serializable
data class M33Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m33Rule1(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 7711) {
        return amount * 25 / 1000
    }
    if (amount % 11 == 0L) {
        return 76
    }
    return 5
}

private fun m33Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2011) {
        return amount * 6 / 1000
    }
    if (amount % 7 == 0L) {
        return 41
    }
    return 5
}

private fun m33Rule3(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5589) {
        return amount * 17 / 1000
    }
    if (amount % 4 == 0L) {
        return 15
    }
    return 4
}

private fun m33Rule4(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8837) {
        return amount * 29 / 1000
    }
    if (amount % 8 == 0L) {
        return 81
    }
    return 2
}

private fun m33Rule5(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5250) {
        return amount * 27 / 1000
    }
    if (amount % 10 == 0L) {
        return 27
    }
    return 8
}

private fun m33Rule6(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7254) {
        return amount * 6 / 1000
    }
    if (amount % 2 == 0L) {
        return 81
    }
    return 9
}

private fun m33Rule7(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6286) {
        return amount * 19 / 1000
    }
    if (amount % 12 == 0L) {
        return 82
    }
    return 0
}

private fun m33Rule8(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 675) {
        return amount * 26 / 1000
    }
    if (amount % 2 == 0L) {
        return 40
    }
    return 8
}

private fun m33Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5488) {
        return amount * 13 / 1000
    }
    if (amount % 3 == 0L) {
        return 76
    }
    return 0
}

private fun m33Rule10(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3721) {
        return amount * 6 / 1000
    }
    if (amount % 9 == 0L) {
        return 99
    }
    return 8
}

private fun m33Rule11(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 8926) {
        return amount * 5 / 1000
    }
    if (amount % 11 == 0L) {
        return 26
    }
    return 6
}

private fun m33Rule12(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 2881) {
        return amount * 6 / 1000
    }
    if (amount % 10 == 0L) {
        return 98
    }
    return 8
}

private fun m33Rule13(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 975) {
        return amount * 4 / 1000
    }
    if (amount % 3 == 0L) {
        return 22
    }
    return 8
}

private fun m33Rule14(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8159) {
        return amount * 20 / 1000
    }
    if (amount % 8 == 0L) {
        return 8
    }
    return 0
}

private fun m33Rule15(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2858) {
        return amount * 23 / 1000
    }
    if (amount % 5 == 0L) {
        return 46
    }
    return 4
}

private fun calculate(req: M33Request): M33Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m33Rule1(sub, qty)
    adj += m33Rule2(sub, qty)
    adj += m33Rule3(sub, qty)
    adj += m33Rule4(sub, qty)
    adj += m33Rule5(sub, qty)
    adj += m33Rule6(sub, qty)
    adj += m33Rule7(sub, qty)
    adj += m33Rule8(sub, qty)
    adj += m33Rule9(sub, qty)
    adj += m33Rule10(sub, qty)
    adj += m33Rule11(sub, qty)
    adj += m33Rule12(sub, qty)
    adj += m33Rule13(sub, qty)
    adj += m33Rule14(sub, qty)
    adj += m33Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M33Quote(33, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m33() {
    post("/m33/quote") {
        call.respond(calculate(call.receive<M33Request>()))
    }
}
