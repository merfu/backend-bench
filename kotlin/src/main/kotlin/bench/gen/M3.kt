package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M3Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M3Request(val customer: String, val items: List<M3Item>)

@Serializable
data class M3Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m3Rule1(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 3159) {
        return amount * 4 / 1000
    }
    if (amount % 7 == 0L) {
        return 77
    }
    return 0
}

private fun m3Rule2(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 503) {
        return amount * 19 / 1000
    }
    if (amount % 4 == 0L) {
        return 69
    }
    return 1
}

private fun m3Rule3(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 917) {
        return amount * 3 / 1000
    }
    if (amount % 5 == 0L) {
        return 79
    }
    return 6
}

private fun m3Rule4(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4632) {
        return amount * 12 / 1000
    }
    if (amount % 11 == 0L) {
        return 47
    }
    return 7
}

private fun m3Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 2389) {
        return amount * 28 / 1000
    }
    if (amount % 9 == 0L) {
        return 60
    }
    return 7
}

private fun m3Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5609) {
        return amount * 3 / 1000
    }
    if (amount % 4 == 0L) {
        return 14
    }
    return 5
}

private fun m3Rule7(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 8341) {
        return amount * 27 / 1000
    }
    if (amount % 13 == 0L) {
        return 21
    }
    return 8
}

private fun m3Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3862) {
        return amount * 17 / 1000
    }
    if (amount % 7 == 0L) {
        return 19
    }
    return 8
}

private fun m3Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5383) {
        return amount * 21 / 1000
    }
    if (amount % 3 == 0L) {
        return 90
    }
    return 4
}

private fun m3Rule10(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6508) {
        return amount * 30 / 1000
    }
    if (amount % 4 == 0L) {
        return 46
    }
    return 3
}

private fun m3Rule11(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8736) {
        return amount * 11 / 1000
    }
    if (amount % 12 == 0L) {
        return 29
    }
    return 9
}

private fun m3Rule12(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4422) {
        return amount * 27 / 1000
    }
    if (amount % 8 == 0L) {
        return 95
    }
    return 3
}

private fun m3Rule13(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 8980) {
        return amount * 16 / 1000
    }
    if (amount % 7 == 0L) {
        return 94
    }
    return 0
}

private fun m3Rule14(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5077) {
        return amount * 16 / 1000
    }
    if (amount % 6 == 0L) {
        return 25
    }
    return 9
}

private fun m3Rule15(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7827) {
        return amount * 26 / 1000
    }
    if (amount % 13 == 0L) {
        return 45
    }
    return 5
}

private fun calculate(req: M3Request): M3Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m3Rule1(sub, qty)
    adj += m3Rule2(sub, qty)
    adj += m3Rule3(sub, qty)
    adj += m3Rule4(sub, qty)
    adj += m3Rule5(sub, qty)
    adj += m3Rule6(sub, qty)
    adj += m3Rule7(sub, qty)
    adj += m3Rule8(sub, qty)
    adj += m3Rule9(sub, qty)
    adj += m3Rule10(sub, qty)
    adj += m3Rule11(sub, qty)
    adj += m3Rule12(sub, qty)
    adj += m3Rule13(sub, qty)
    adj += m3Rule14(sub, qty)
    adj += m3Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M3Quote(3, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m3() {
    post("/m3/quote") {
        call.respond(calculate(call.receive<M3Request>()))
    }
}
