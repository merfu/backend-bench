package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M18Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M18Request(val customer: String, val items: List<M18Item>)

@Serializable
data class M18Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m18Rule1(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4201) {
        return amount * 4 / 1000
    }
    if (amount % 6 == 0L) {
        return 30
    }
    return 0
}

private fun m18Rule2(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5997) {
        return amount * 29 / 1000
    }
    if (amount % 13 == 0L) {
        return 89
    }
    return 4
}

private fun m18Rule3(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4857) {
        return amount * 21 / 1000
    }
    if (amount % 10 == 0L) {
        return 87
    }
    return 6
}

private fun m18Rule4(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 4846) {
        return amount * 10 / 1000
    }
    if (amount % 12 == 0L) {
        return 28
    }
    return 1
}

private fun m18Rule5(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 749) {
        return amount * 6 / 1000
    }
    if (amount % 6 == 0L) {
        return 31
    }
    return 3
}

private fun m18Rule6(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 5855) {
        return amount * 7 / 1000
    }
    if (amount % 8 == 0L) {
        return 43
    }
    return 9
}

private fun m18Rule7(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6716) {
        return amount * 30 / 1000
    }
    if (amount % 12 == 0L) {
        return 89
    }
    return 8
}

private fun m18Rule8(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8235) {
        return amount * 27 / 1000
    }
    if (amount % 10 == 0L) {
        return 90
    }
    return 0
}

private fun m18Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7663) {
        return amount * 24 / 1000
    }
    if (amount % 5 == 0L) {
        return 74
    }
    return 4
}

private fun m18Rule10(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6915) {
        return amount * 20 / 1000
    }
    if (amount % 11 == 0L) {
        return 10
    }
    return 9
}

private fun m18Rule11(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2869) {
        return amount * 2 / 1000
    }
    if (amount % 2 == 0L) {
        return 15
    }
    return 1
}

private fun m18Rule12(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 6150) {
        return amount * 5 / 1000
    }
    if (amount % 13 == 0L) {
        return 4
    }
    return 0
}

private fun m18Rule13(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2767) {
        return amount * 23 / 1000
    }
    if (amount % 12 == 0L) {
        return 82
    }
    return 0
}

private fun m18Rule14(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1264) {
        return amount * 3 / 1000
    }
    if (amount % 11 == 0L) {
        return 98
    }
    return 5
}

private fun m18Rule15(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1580) {
        return amount * 29 / 1000
    }
    if (amount % 13 == 0L) {
        return 50
    }
    return 1
}

private fun calculate(req: M18Request): M18Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m18Rule1(sub, qty)
    adj += m18Rule2(sub, qty)
    adj += m18Rule3(sub, qty)
    adj += m18Rule4(sub, qty)
    adj += m18Rule5(sub, qty)
    adj += m18Rule6(sub, qty)
    adj += m18Rule7(sub, qty)
    adj += m18Rule8(sub, qty)
    adj += m18Rule9(sub, qty)
    adj += m18Rule10(sub, qty)
    adj += m18Rule11(sub, qty)
    adj += m18Rule12(sub, qty)
    adj += m18Rule13(sub, qty)
    adj += m18Rule14(sub, qty)
    adj += m18Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M18Quote(18, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m18() {
    post("/m18/quote") {
        call.respond(calculate(call.receive<M18Request>()))
    }
}
