package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M23Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M23Request(val customer: String, val items: List<M23Item>)

@Serializable
data class M23Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m23Rule1(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1788) {
        return amount * 24 / 1000
    }
    if (amount % 9 == 0L) {
        return 86
    }
    return 1
}

private fun m23Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2440) {
        return amount * 9 / 1000
    }
    if (amount % 8 == 0L) {
        return 30
    }
    return 2
}

private fun m23Rule3(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8578) {
        return amount * 18 / 1000
    }
    if (amount % 2 == 0L) {
        return 62
    }
    return 7
}

private fun m23Rule4(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8550) {
        return amount * 8 / 1000
    }
    if (amount % 9 == 0L) {
        return 22
    }
    return 8
}

private fun m23Rule5(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3127) {
        return amount * 27 / 1000
    }
    if (amount % 7 == 0L) {
        return 60
    }
    return 9
}

private fun m23Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5363) {
        return amount * 27 / 1000
    }
    if (amount % 9 == 0L) {
        return 48
    }
    return 6
}

private fun m23Rule7(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1735) {
        return amount * 6 / 1000
    }
    if (amount % 12 == 0L) {
        return 47
    }
    return 0
}

private fun m23Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1251) {
        return amount * 22 / 1000
    }
    if (amount % 13 == 0L) {
        return 43
    }
    return 1
}

private fun m23Rule9(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8432) {
        return amount * 16 / 1000
    }
    if (amount % 4 == 0L) {
        return 5
    }
    return 3
}

private fun m23Rule10(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 2579) {
        return amount * 11 / 1000
    }
    if (amount % 3 == 0L) {
        return 85
    }
    return 5
}

private fun m23Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8274) {
        return amount * 25 / 1000
    }
    if (amount % 10 == 0L) {
        return 71
    }
    return 3
}

private fun m23Rule12(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7630) {
        return amount * 11 / 1000
    }
    if (amount % 8 == 0L) {
        return 33
    }
    return 8
}

private fun m23Rule13(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5237) {
        return amount * 10 / 1000
    }
    if (amount % 7 == 0L) {
        return 64
    }
    return 6
}

private fun m23Rule14(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8753) {
        return amount * 9 / 1000
    }
    if (amount % 10 == 0L) {
        return 45
    }
    return 3
}

private fun m23Rule15(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2432) {
        return amount * 11 / 1000
    }
    if (amount % 5 == 0L) {
        return 41
    }
    return 4
}

private fun calculate(req: M23Request): M23Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m23Rule1(sub, qty)
    adj += m23Rule2(sub, qty)
    adj += m23Rule3(sub, qty)
    adj += m23Rule4(sub, qty)
    adj += m23Rule5(sub, qty)
    adj += m23Rule6(sub, qty)
    adj += m23Rule7(sub, qty)
    adj += m23Rule8(sub, qty)
    adj += m23Rule9(sub, qty)
    adj += m23Rule10(sub, qty)
    adj += m23Rule11(sub, qty)
    adj += m23Rule12(sub, qty)
    adj += m23Rule13(sub, qty)
    adj += m23Rule14(sub, qty)
    adj += m23Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M23Quote(23, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m23() {
    post("/m23/quote") {
        call.respond(calculate(call.receive<M23Request>()))
    }
}
