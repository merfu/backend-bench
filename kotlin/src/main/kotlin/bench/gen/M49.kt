package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M49Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M49Request(val customer: String, val items: List<M49Item>)

@Serializable
data class M49Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m49Rule1(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2744) {
        return amount * 28 / 1000
    }
    if (amount % 3 == 0L) {
        return 77
    }
    return 7
}

private fun m49Rule2(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 732) {
        return amount * 30 / 1000
    }
    if (amount % 13 == 0L) {
        return 72
    }
    return 2
}

private fun m49Rule3(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4117) {
        return amount * 22 / 1000
    }
    if (amount % 13 == 0L) {
        return 87
    }
    return 4
}

private fun m49Rule4(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 3104) {
        return amount * 5 / 1000
    }
    if (amount % 13 == 0L) {
        return 27
    }
    return 8
}

private fun m49Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 8129) {
        return amount * 4 / 1000
    }
    if (amount % 5 == 0L) {
        return 12
    }
    return 0
}

private fun m49Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4166) {
        return amount * 22 / 1000
    }
    if (amount % 6 == 0L) {
        return 91
    }
    return 7
}

private fun m49Rule7(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 3036) {
        return amount * 28 / 1000
    }
    if (amount % 2 == 0L) {
        return 90
    }
    return 2
}

private fun m49Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3123) {
        return amount * 27 / 1000
    }
    if (amount % 9 == 0L) {
        return 38
    }
    return 3
}

private fun m49Rule9(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 3022) {
        return amount * 10 / 1000
    }
    if (amount % 6 == 0L) {
        return 42
    }
    return 8
}

private fun m49Rule10(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2988) {
        return amount * 26 / 1000
    }
    if (amount % 12 == 0L) {
        return 30
    }
    return 6
}

private fun m49Rule11(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5867) {
        return amount * 13 / 1000
    }
    if (amount % 4 == 0L) {
        return 83
    }
    return 4
}

private fun m49Rule12(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2033) {
        return amount * 7 / 1000
    }
    if (amount % 9 == 0L) {
        return 20
    }
    return 2
}

private fun m49Rule13(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 5958) {
        return amount * 22 / 1000
    }
    if (amount % 8 == 0L) {
        return 15
    }
    return 0
}

private fun m49Rule14(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2500) {
        return amount * 22 / 1000
    }
    if (amount % 5 == 0L) {
        return 84
    }
    return 8
}

private fun m49Rule15(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1694) {
        return amount * 10 / 1000
    }
    if (amount % 9 == 0L) {
        return 45
    }
    return 0
}

private fun calculate(req: M49Request): M49Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m49Rule1(sub, qty)
    adj += m49Rule2(sub, qty)
    adj += m49Rule3(sub, qty)
    adj += m49Rule4(sub, qty)
    adj += m49Rule5(sub, qty)
    adj += m49Rule6(sub, qty)
    adj += m49Rule7(sub, qty)
    adj += m49Rule8(sub, qty)
    adj += m49Rule9(sub, qty)
    adj += m49Rule10(sub, qty)
    adj += m49Rule11(sub, qty)
    adj += m49Rule12(sub, qty)
    adj += m49Rule13(sub, qty)
    adj += m49Rule14(sub, qty)
    adj += m49Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M49Quote(49, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m49() {
    post("/m49/quote") {
        call.respond(calculate(call.receive<M49Request>()))
    }
}
