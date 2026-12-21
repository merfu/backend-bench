package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M17Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M17Request(val customer: String, val items: List<M17Item>)

@Serializable
data class M17Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m17Rule1(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8501) {
        return amount * 8 / 1000
    }
    if (amount % 11 == 0L) {
        return 84
    }
    return 0
}

private fun m17Rule2(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1391) {
        return amount * 1 / 1000
    }
    if (amount % 11 == 0L) {
        return 46
    }
    return 4
}

private fun m17Rule3(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6351) {
        return amount * 18 / 1000
    }
    if (amount % 5 == 0L) {
        return 53
    }
    return 9
}

private fun m17Rule4(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2690) {
        return amount * 7 / 1000
    }
    if (amount % 7 == 0L) {
        return 80
    }
    return 7
}

private fun m17Rule5(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2707) {
        return amount * 1 / 1000
    }
    if (amount % 5 == 0L) {
        return 91
    }
    return 2
}

private fun m17Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2069) {
        return amount * 3 / 1000
    }
    if (amount % 12 == 0L) {
        return 19
    }
    return 4
}

private fun m17Rule7(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4829) {
        return amount * 1 / 1000
    }
    if (amount % 2 == 0L) {
        return 83
    }
    return 8
}

private fun m17Rule8(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7770) {
        return amount * 20 / 1000
    }
    if (amount % 10 == 0L) {
        return 94
    }
    return 7
}

private fun m17Rule9(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 3204) {
        return amount * 29 / 1000
    }
    if (amount % 2 == 0L) {
        return 6
    }
    return 0
}

private fun m17Rule10(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 913) {
        return amount * 13 / 1000
    }
    if (amount % 4 == 0L) {
        return 31
    }
    return 2
}

private fun m17Rule11(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2218) {
        return amount * 1 / 1000
    }
    if (amount % 11 == 0L) {
        return 71
    }
    return 3
}

private fun m17Rule12(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 7269) {
        return amount * 7 / 1000
    }
    if (amount % 10 == 0L) {
        return 78
    }
    return 8
}

private fun m17Rule13(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 3361) {
        return amount * 17 / 1000
    }
    if (amount % 6 == 0L) {
        return 9
    }
    return 4
}

private fun m17Rule14(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 8330) {
        return amount * 23 / 1000
    }
    if (amount % 10 == 0L) {
        return 1
    }
    return 6
}

private fun m17Rule15(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 8122) {
        return amount * 3 / 1000
    }
    if (amount % 13 == 0L) {
        return 84
    }
    return 7
}

private fun calculate(req: M17Request): M17Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m17Rule1(sub, qty)
    adj += m17Rule2(sub, qty)
    adj += m17Rule3(sub, qty)
    adj += m17Rule4(sub, qty)
    adj += m17Rule5(sub, qty)
    adj += m17Rule6(sub, qty)
    adj += m17Rule7(sub, qty)
    adj += m17Rule8(sub, qty)
    adj += m17Rule9(sub, qty)
    adj += m17Rule10(sub, qty)
    adj += m17Rule11(sub, qty)
    adj += m17Rule12(sub, qty)
    adj += m17Rule13(sub, qty)
    adj += m17Rule14(sub, qty)
    adj += m17Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M17Quote(17, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m17() {
    post("/m17/quote") {
        call.respond(calculate(call.receive<M17Request>()))
    }
}
