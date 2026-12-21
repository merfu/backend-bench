package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M15Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M15Request(val customer: String, val items: List<M15Item>)

@Serializable
data class M15Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m15Rule1(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 3733) {
        return amount * 10 / 1000
    }
    if (amount % 4 == 0L) {
        return 6
    }
    return 7
}

private fun m15Rule2(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 1374) {
        return amount * 20 / 1000
    }
    if (amount % 12 == 0L) {
        return 50
    }
    return 1
}

private fun m15Rule3(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4138) {
        return amount * 20 / 1000
    }
    if (amount % 8 == 0L) {
        return 79
    }
    return 3
}

private fun m15Rule4(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 3497) {
        return amount * 19 / 1000
    }
    if (amount % 5 == 0L) {
        return 6
    }
    return 6
}

private fun m15Rule5(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3063) {
        return amount * 13 / 1000
    }
    if (amount % 7 == 0L) {
        return 16
    }
    return 2
}

private fun m15Rule6(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 3655) {
        return amount * 2 / 1000
    }
    if (amount % 10 == 0L) {
        return 97
    }
    return 0
}

private fun m15Rule7(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2428) {
        return amount * 13 / 1000
    }
    if (amount % 11 == 0L) {
        return 59
    }
    return 8
}

private fun m15Rule8(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7382) {
        return amount * 10 / 1000
    }
    if (amount % 11 == 0L) {
        return 32
    }
    return 6
}

private fun m15Rule9(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 6520) {
        return amount * 15 / 1000
    }
    if (amount % 10 == 0L) {
        return 57
    }
    return 2
}

private fun m15Rule10(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 557) {
        return amount * 20 / 1000
    }
    if (amount % 9 == 0L) {
        return 60
    }
    return 3
}

private fun m15Rule11(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8008) {
        return amount * 27 / 1000
    }
    if (amount % 4 == 0L) {
        return 61
    }
    return 6
}

private fun m15Rule12(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1599) {
        return amount * 5 / 1000
    }
    if (amount % 7 == 0L) {
        return 56
    }
    return 5
}

private fun m15Rule13(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 7741) {
        return amount * 17 / 1000
    }
    if (amount % 10 == 0L) {
        return 85
    }
    return 0
}

private fun m15Rule14(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2634) {
        return amount * 3 / 1000
    }
    if (amount % 13 == 0L) {
        return 41
    }
    return 8
}

private fun m15Rule15(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1389) {
        return amount * 25 / 1000
    }
    if (amount % 10 == 0L) {
        return 49
    }
    return 2
}

private fun calculate(req: M15Request): M15Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m15Rule1(sub, qty)
    adj += m15Rule2(sub, qty)
    adj += m15Rule3(sub, qty)
    adj += m15Rule4(sub, qty)
    adj += m15Rule5(sub, qty)
    adj += m15Rule6(sub, qty)
    adj += m15Rule7(sub, qty)
    adj += m15Rule8(sub, qty)
    adj += m15Rule9(sub, qty)
    adj += m15Rule10(sub, qty)
    adj += m15Rule11(sub, qty)
    adj += m15Rule12(sub, qty)
    adj += m15Rule13(sub, qty)
    adj += m15Rule14(sub, qty)
    adj += m15Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M15Quote(15, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m15() {
    post("/m15/quote") {
        call.respond(calculate(call.receive<M15Request>()))
    }
}
