package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M8Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M8Request(val customer: String, val items: List<M8Item>)

@Serializable
data class M8Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m8Rule1(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4267) {
        return amount * 3 / 1000
    }
    if (amount % 2 == 0L) {
        return 6
    }
    return 2
}

private fun m8Rule2(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2218) {
        return amount * 13 / 1000
    }
    if (amount % 9 == 0L) {
        return 72
    }
    return 0
}

private fun m8Rule3(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4506) {
        return amount * 16 / 1000
    }
    if (amount % 6 == 0L) {
        return 1
    }
    return 7
}

private fun m8Rule4(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 8740) {
        return amount * 29 / 1000
    }
    if (amount % 10 == 0L) {
        return 12
    }
    return 8
}

private fun m8Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 8263) {
        return amount * 9 / 1000
    }
    if (amount % 3 == 0L) {
        return 34
    }
    return 3
}

private fun m8Rule6(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4280) {
        return amount * 24 / 1000
    }
    if (amount % 12 == 0L) {
        return 59
    }
    return 7
}

private fun m8Rule7(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1757) {
        return amount * 16 / 1000
    }
    if (amount % 12 == 0L) {
        return 37
    }
    return 0
}

private fun m8Rule8(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1769) {
        return amount * 20 / 1000
    }
    if (amount % 4 == 0L) {
        return 43
    }
    return 4
}

private fun m8Rule9(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2686) {
        return amount * 1 / 1000
    }
    if (amount % 9 == 0L) {
        return 8
    }
    return 7
}

private fun m8Rule10(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2130) {
        return amount * 23 / 1000
    }
    if (amount % 5 == 0L) {
        return 87
    }
    return 7
}

private fun m8Rule11(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 8962) {
        return amount * 10 / 1000
    }
    if (amount % 9 == 0L) {
        return 60
    }
    return 7
}

private fun m8Rule12(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3764) {
        return amount * 10 / 1000
    }
    if (amount % 3 == 0L) {
        return 61
    }
    return 0
}

private fun m8Rule13(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 8019) {
        return amount * 3 / 1000
    }
    if (amount % 10 == 0L) {
        return 58
    }
    return 4
}

private fun m8Rule14(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 3937) {
        return amount * 30 / 1000
    }
    if (amount % 5 == 0L) {
        return 10
    }
    return 9
}

private fun m8Rule15(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 2822) {
        return amount * 24 / 1000
    }
    if (amount % 10 == 0L) {
        return 34
    }
    return 5
}

private fun calculate(req: M8Request): M8Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m8Rule1(sub, qty)
    adj += m8Rule2(sub, qty)
    adj += m8Rule3(sub, qty)
    adj += m8Rule4(sub, qty)
    adj += m8Rule5(sub, qty)
    adj += m8Rule6(sub, qty)
    adj += m8Rule7(sub, qty)
    adj += m8Rule8(sub, qty)
    adj += m8Rule9(sub, qty)
    adj += m8Rule10(sub, qty)
    adj += m8Rule11(sub, qty)
    adj += m8Rule12(sub, qty)
    adj += m8Rule13(sub, qty)
    adj += m8Rule14(sub, qty)
    adj += m8Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M8Quote(8, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m8() {
    post("/m8/quote") {
        call.respond(calculate(call.receive<M8Request>()))
    }
}
