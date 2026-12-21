package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M48Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M48Request(val customer: String, val items: List<M48Item>)

@Serializable
data class M48Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m48Rule1(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3774) {
        return amount * 23 / 1000
    }
    if (amount % 7 == 0L) {
        return 62
    }
    return 0
}

private fun m48Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 7347) {
        return amount * 27 / 1000
    }
    if (amount % 11 == 0L) {
        return 18
    }
    return 6
}

private fun m48Rule3(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2884) {
        return amount * 11 / 1000
    }
    if (amount % 7 == 0L) {
        return 25
    }
    return 8
}

private fun m48Rule4(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3549) {
        return amount * 18 / 1000
    }
    if (amount % 6 == 0L) {
        return 67
    }
    return 4
}

private fun m48Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5628) {
        return amount * 13 / 1000
    }
    if (amount % 6 == 0L) {
        return 85
    }
    return 4
}

private fun m48Rule6(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6968) {
        return amount * 17 / 1000
    }
    if (amount % 8 == 0L) {
        return 88
    }
    return 0
}

private fun m48Rule7(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5488) {
        return amount * 8 / 1000
    }
    if (amount % 8 == 0L) {
        return 56
    }
    return 8
}

private fun m48Rule8(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5496) {
        return amount * 7 / 1000
    }
    if (amount % 4 == 0L) {
        return 7
    }
    return 3
}

private fun m48Rule9(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6624) {
        return amount * 30 / 1000
    }
    if (amount % 9 == 0L) {
        return 85
    }
    return 7
}

private fun m48Rule10(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 6492) {
        return amount * 30 / 1000
    }
    if (amount % 7 == 0L) {
        return 26
    }
    return 7
}

private fun m48Rule11(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1338) {
        return amount * 24 / 1000
    }
    if (amount % 7 == 0L) {
        return 2
    }
    return 8
}

private fun m48Rule12(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 7199) {
        return amount * 19 / 1000
    }
    if (amount % 7 == 0L) {
        return 5
    }
    return 4
}

private fun m48Rule13(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7694) {
        return amount * 10 / 1000
    }
    if (amount % 5 == 0L) {
        return 91
    }
    return 3
}

private fun m48Rule14(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 7151) {
        return amount * 30 / 1000
    }
    if (amount % 13 == 0L) {
        return 57
    }
    return 3
}

private fun m48Rule15(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1445) {
        return amount * 6 / 1000
    }
    if (amount % 8 == 0L) {
        return 82
    }
    return 1
}

private fun calculate(req: M48Request): M48Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m48Rule1(sub, qty)
    adj += m48Rule2(sub, qty)
    adj += m48Rule3(sub, qty)
    adj += m48Rule4(sub, qty)
    adj += m48Rule5(sub, qty)
    adj += m48Rule6(sub, qty)
    adj += m48Rule7(sub, qty)
    adj += m48Rule8(sub, qty)
    adj += m48Rule9(sub, qty)
    adj += m48Rule10(sub, qty)
    adj += m48Rule11(sub, qty)
    adj += m48Rule12(sub, qty)
    adj += m48Rule13(sub, qty)
    adj += m48Rule14(sub, qty)
    adj += m48Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M48Quote(48, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m48() {
    post("/m48/quote") {
        call.respond(calculate(call.receive<M48Request>()))
    }
}
