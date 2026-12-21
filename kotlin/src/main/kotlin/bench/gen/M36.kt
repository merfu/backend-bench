package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M36Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M36Request(val customer: String, val items: List<M36Item>)

@Serializable
data class M36Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m36Rule1(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7062) {
        return amount * 12 / 1000
    }
    if (amount % 12 == 0L) {
        return 13
    }
    return 2
}

private fun m36Rule2(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2387) {
        return amount * 9 / 1000
    }
    if (amount % 11 == 0L) {
        return 94
    }
    return 3
}

private fun m36Rule3(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7129) {
        return amount * 2 / 1000
    }
    if (amount % 11 == 0L) {
        return 21
    }
    return 6
}

private fun m36Rule4(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5465) {
        return amount * 5 / 1000
    }
    if (amount % 8 == 0L) {
        return 95
    }
    return 0
}

private fun m36Rule5(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5594) {
        return amount * 21 / 1000
    }
    if (amount % 12 == 0L) {
        return 23
    }
    return 9
}

private fun m36Rule6(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 8657) {
        return amount * 23 / 1000
    }
    if (amount % 10 == 0L) {
        return 33
    }
    return 6
}

private fun m36Rule7(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 515) {
        return amount * 4 / 1000
    }
    if (amount % 12 == 0L) {
        return 37
    }
    return 0
}

private fun m36Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4505) {
        return amount * 22 / 1000
    }
    if (amount % 3 == 0L) {
        return 5
    }
    return 5
}

private fun m36Rule9(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6163) {
        return amount * 24 / 1000
    }
    if (amount % 3 == 0L) {
        return 54
    }
    return 6
}

private fun m36Rule10(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5106) {
        return amount * 17 / 1000
    }
    if (amount % 3 == 0L) {
        return 45
    }
    return 6
}

private fun m36Rule11(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6075) {
        return amount * 23 / 1000
    }
    if (amount % 10 == 0L) {
        return 95
    }
    return 7
}

private fun m36Rule12(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1389) {
        return amount * 22 / 1000
    }
    if (amount % 13 == 0L) {
        return 27
    }
    return 6
}

private fun m36Rule13(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2591) {
        return amount * 16 / 1000
    }
    if (amount % 5 == 0L) {
        return 6
    }
    return 8
}

private fun m36Rule14(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 3359) {
        return amount * 18 / 1000
    }
    if (amount % 4 == 0L) {
        return 82
    }
    return 3
}

private fun m36Rule15(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 4764) {
        return amount * 8 / 1000
    }
    if (amount % 2 == 0L) {
        return 22
    }
    return 5
}

private fun calculate(req: M36Request): M36Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m36Rule1(sub, qty)
    adj += m36Rule2(sub, qty)
    adj += m36Rule3(sub, qty)
    adj += m36Rule4(sub, qty)
    adj += m36Rule5(sub, qty)
    adj += m36Rule6(sub, qty)
    adj += m36Rule7(sub, qty)
    adj += m36Rule8(sub, qty)
    adj += m36Rule9(sub, qty)
    adj += m36Rule10(sub, qty)
    adj += m36Rule11(sub, qty)
    adj += m36Rule12(sub, qty)
    adj += m36Rule13(sub, qty)
    adj += m36Rule14(sub, qty)
    adj += m36Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M36Quote(36, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m36() {
    post("/m36/quote") {
        call.respond(calculate(call.receive<M36Request>()))
    }
}
