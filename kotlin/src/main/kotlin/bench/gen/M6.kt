package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M6Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M6Request(val customer: String, val items: List<M6Item>)

@Serializable
data class M6Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m6Rule1(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 5931) {
        return amount * 17 / 1000
    }
    if (amount % 11 == 0L) {
        return 38
    }
    return 8
}

private fun m6Rule2(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 2348) {
        return amount * 30 / 1000
    }
    if (amount % 5 == 0L) {
        return 14
    }
    return 1
}

private fun m6Rule3(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 4955) {
        return amount * 2 / 1000
    }
    if (amount % 4 == 0L) {
        return 35
    }
    return 2
}

private fun m6Rule4(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4737) {
        return amount * 13 / 1000
    }
    if (amount % 4 == 0L) {
        return 69
    }
    return 8
}

private fun m6Rule5(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5858) {
        return amount * 3 / 1000
    }
    if (amount % 6 == 0L) {
        return 8
    }
    return 2
}

private fun m6Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1686) {
        return amount * 9 / 1000
    }
    if (amount % 2 == 0L) {
        return 82
    }
    return 1
}

private fun m6Rule7(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1872) {
        return amount * 20 / 1000
    }
    if (amount % 5 == 0L) {
        return 9
    }
    return 4
}

private fun m6Rule8(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 7934) {
        return amount * 1 / 1000
    }
    if (amount % 7 == 0L) {
        return 71
    }
    return 6
}

private fun m6Rule9(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2617) {
        return amount * 2 / 1000
    }
    if (amount % 10 == 0L) {
        return 91
    }
    return 3
}

private fun m6Rule10(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3145) {
        return amount * 9 / 1000
    }
    if (amount % 2 == 0L) {
        return 24
    }
    return 3
}

private fun m6Rule11(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5497) {
        return amount * 17 / 1000
    }
    if (amount % 5 == 0L) {
        return 38
    }
    return 7
}

private fun m6Rule12(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3414) {
        return amount * 9 / 1000
    }
    if (amount % 7 == 0L) {
        return 3
    }
    return 4
}

private fun m6Rule13(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 751) {
        return amount * 1 / 1000
    }
    if (amount % 13 == 0L) {
        return 65
    }
    return 8
}

private fun m6Rule14(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 8925) {
        return amount * 16 / 1000
    }
    if (amount % 5 == 0L) {
        return 58
    }
    return 1
}

private fun m6Rule15(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 8610) {
        return amount * 18 / 1000
    }
    if (amount % 8 == 0L) {
        return 65
    }
    return 4
}

private fun calculate(req: M6Request): M6Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m6Rule1(sub, qty)
    adj += m6Rule2(sub, qty)
    adj += m6Rule3(sub, qty)
    adj += m6Rule4(sub, qty)
    adj += m6Rule5(sub, qty)
    adj += m6Rule6(sub, qty)
    adj += m6Rule7(sub, qty)
    adj += m6Rule8(sub, qty)
    adj += m6Rule9(sub, qty)
    adj += m6Rule10(sub, qty)
    adj += m6Rule11(sub, qty)
    adj += m6Rule12(sub, qty)
    adj += m6Rule13(sub, qty)
    adj += m6Rule14(sub, qty)
    adj += m6Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M6Quote(6, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m6() {
    post("/m6/quote") {
        call.respond(calculate(call.receive<M6Request>()))
    }
}
