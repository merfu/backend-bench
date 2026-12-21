package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M11Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M11Request(val customer: String, val items: List<M11Item>)

@Serializable
data class M11Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m11Rule1(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5477) {
        return amount * 5 / 1000
    }
    if (amount % 12 == 0L) {
        return 33
    }
    return 8
}

private fun m11Rule2(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 2337) {
        return amount * 4 / 1000
    }
    if (amount % 3 == 0L) {
        return 39
    }
    return 8
}

private fun m11Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6858) {
        return amount * 9 / 1000
    }
    if (amount % 5 == 0L) {
        return 77
    }
    return 0
}

private fun m11Rule4(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5440) {
        return amount * 15 / 1000
    }
    if (amount % 6 == 0L) {
        return 41
    }
    return 3
}

private fun m11Rule5(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4346) {
        return amount * 18 / 1000
    }
    if (amount % 5 == 0L) {
        return 4
    }
    return 6
}

private fun m11Rule6(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1406) {
        return amount * 1 / 1000
    }
    if (amount % 5 == 0L) {
        return 64
    }
    return 6
}

private fun m11Rule7(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 4714) {
        return amount * 8 / 1000
    }
    if (amount % 12 == 0L) {
        return 55
    }
    return 5
}

private fun m11Rule8(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 8576) {
        return amount * 2 / 1000
    }
    if (amount % 13 == 0L) {
        return 44
    }
    return 6
}

private fun m11Rule9(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 6993) {
        return amount * 7 / 1000
    }
    if (amount % 2 == 0L) {
        return 38
    }
    return 8
}

private fun m11Rule10(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3862) {
        return amount * 16 / 1000
    }
    if (amount % 5 == 0L) {
        return 40
    }
    return 3
}

private fun m11Rule11(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 8120) {
        return amount * 8 / 1000
    }
    if (amount % 6 == 0L) {
        return 98
    }
    return 4
}

private fun m11Rule12(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 8622) {
        return amount * 20 / 1000
    }
    if (amount % 4 == 0L) {
        return 29
    }
    return 7
}

private fun m11Rule13(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1424) {
        return amount * 20 / 1000
    }
    if (amount % 4 == 0L) {
        return 51
    }
    return 0
}

private fun m11Rule14(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 887) {
        return amount * 20 / 1000
    }
    if (amount % 4 == 0L) {
        return 54
    }
    return 0
}

private fun m11Rule15(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3516) {
        return amount * 13 / 1000
    }
    if (amount % 9 == 0L) {
        return 92
    }
    return 5
}

private fun calculate(req: M11Request): M11Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m11Rule1(sub, qty)
    adj += m11Rule2(sub, qty)
    adj += m11Rule3(sub, qty)
    adj += m11Rule4(sub, qty)
    adj += m11Rule5(sub, qty)
    adj += m11Rule6(sub, qty)
    adj += m11Rule7(sub, qty)
    adj += m11Rule8(sub, qty)
    adj += m11Rule9(sub, qty)
    adj += m11Rule10(sub, qty)
    adj += m11Rule11(sub, qty)
    adj += m11Rule12(sub, qty)
    adj += m11Rule13(sub, qty)
    adj += m11Rule14(sub, qty)
    adj += m11Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M11Quote(11, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m11() {
    post("/m11/quote") {
        call.respond(calculate(call.receive<M11Request>()))
    }
}
