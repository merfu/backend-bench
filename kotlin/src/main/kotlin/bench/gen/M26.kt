package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M26Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M26Request(val customer: String, val items: List<M26Item>)

@Serializable
data class M26Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m26Rule1(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2804) {
        return amount * 26 / 1000
    }
    if (amount % 11 == 0L) {
        return 19
    }
    return 4
}

private fun m26Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8691) {
        return amount * 12 / 1000
    }
    if (amount % 10 == 0L) {
        return 11
    }
    return 8
}

private fun m26Rule3(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8442) {
        return amount * 26 / 1000
    }
    if (amount % 8 == 0L) {
        return 26
    }
    return 3
}

private fun m26Rule4(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1443) {
        return amount * 22 / 1000
    }
    if (amount % 8 == 0L) {
        return 60
    }
    return 3
}

private fun m26Rule5(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 653) {
        return amount * 26 / 1000
    }
    if (amount % 8 == 0L) {
        return 59
    }
    return 8
}

private fun m26Rule6(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6318) {
        return amount * 25 / 1000
    }
    if (amount % 3 == 0L) {
        return 30
    }
    return 6
}

private fun m26Rule7(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 4752) {
        return amount * 29 / 1000
    }
    if (amount % 10 == 0L) {
        return 42
    }
    return 7
}

private fun m26Rule8(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3807) {
        return amount * 7 / 1000
    }
    if (amount % 5 == 0L) {
        return 25
    }
    return 1
}

private fun m26Rule9(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 5248) {
        return amount * 12 / 1000
    }
    if (amount % 11 == 0L) {
        return 73
    }
    return 5
}

private fun m26Rule10(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 8974) {
        return amount * 28 / 1000
    }
    if (amount % 4 == 0L) {
        return 32
    }
    return 0
}

private fun m26Rule11(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6628) {
        return amount * 28 / 1000
    }
    if (amount % 3 == 0L) {
        return 48
    }
    return 7
}

private fun m26Rule12(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3058) {
        return amount * 11 / 1000
    }
    if (amount % 11 == 0L) {
        return 4
    }
    return 5
}

private fun m26Rule13(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 837) {
        return amount * 4 / 1000
    }
    if (amount % 2 == 0L) {
        return 27
    }
    return 9
}

private fun m26Rule14(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 3999) {
        return amount * 9 / 1000
    }
    if (amount % 6 == 0L) {
        return 55
    }
    return 1
}

private fun m26Rule15(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2644) {
        return amount * 9 / 1000
    }
    if (amount % 2 == 0L) {
        return 44
    }
    return 3
}

private fun calculate(req: M26Request): M26Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m26Rule1(sub, qty)
    adj += m26Rule2(sub, qty)
    adj += m26Rule3(sub, qty)
    adj += m26Rule4(sub, qty)
    adj += m26Rule5(sub, qty)
    adj += m26Rule6(sub, qty)
    adj += m26Rule7(sub, qty)
    adj += m26Rule8(sub, qty)
    adj += m26Rule9(sub, qty)
    adj += m26Rule10(sub, qty)
    adj += m26Rule11(sub, qty)
    adj += m26Rule12(sub, qty)
    adj += m26Rule13(sub, qty)
    adj += m26Rule14(sub, qty)
    adj += m26Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M26Quote(26, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m26() {
    post("/m26/quote") {
        call.respond(calculate(call.receive<M26Request>()))
    }
}
