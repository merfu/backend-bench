package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M1Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M1Request(val customer: String, val items: List<M1Item>)

@Serializable
data class M1Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m1Rule1(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2971) {
        return amount * 13 / 1000
    }
    if (amount % 12 == 0L) {
        return 7
    }
    return 1
}

private fun m1Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2042) {
        return amount * 12 / 1000
    }
    if (amount % 11 == 0L) {
        return 8
    }
    return 8
}

private fun m1Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1114) {
        return amount * 3 / 1000
    }
    if (amount % 8 == 0L) {
        return 54
    }
    return 1
}

private fun m1Rule4(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1986) {
        return amount * 18 / 1000
    }
    if (amount % 8 == 0L) {
        return 8
    }
    return 9
}

private fun m1Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 4157) {
        return amount * 21 / 1000
    }
    if (amount % 12 == 0L) {
        return 75
    }
    return 0
}

private fun m1Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1312) {
        return amount * 8 / 1000
    }
    if (amount % 2 == 0L) {
        return 72
    }
    return 2
}

private fun m1Rule7(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7367) {
        return amount * 5 / 1000
    }
    if (amount % 10 == 0L) {
        return 16
    }
    return 9
}

private fun m1Rule8(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 3461) {
        return amount * 4 / 1000
    }
    if (amount % 11 == 0L) {
        return 74
    }
    return 3
}

private fun m1Rule9(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2096) {
        return amount * 18 / 1000
    }
    if (amount % 13 == 0L) {
        return 9
    }
    return 9
}

private fun m1Rule10(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3874) {
        return amount * 16 / 1000
    }
    if (amount % 12 == 0L) {
        return 69
    }
    return 6
}

private fun m1Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8128) {
        return amount * 19 / 1000
    }
    if (amount % 9 == 0L) {
        return 47
    }
    return 4
}

private fun m1Rule12(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 3445) {
        return amount * 23 / 1000
    }
    if (amount % 5 == 0L) {
        return 11
    }
    return 9
}

private fun m1Rule13(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 8611) {
        return amount * 29 / 1000
    }
    if (amount % 7 == 0L) {
        return 94
    }
    return 7
}

private fun m1Rule14(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1699) {
        return amount * 4 / 1000
    }
    if (amount % 10 == 0L) {
        return 54
    }
    return 2
}

private fun m1Rule15(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2990) {
        return amount * 30 / 1000
    }
    if (amount % 9 == 0L) {
        return 54
    }
    return 0
}

private fun calculate(req: M1Request): M1Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m1Rule1(sub, qty)
    adj += m1Rule2(sub, qty)
    adj += m1Rule3(sub, qty)
    adj += m1Rule4(sub, qty)
    adj += m1Rule5(sub, qty)
    adj += m1Rule6(sub, qty)
    adj += m1Rule7(sub, qty)
    adj += m1Rule8(sub, qty)
    adj += m1Rule9(sub, qty)
    adj += m1Rule10(sub, qty)
    adj += m1Rule11(sub, qty)
    adj += m1Rule12(sub, qty)
    adj += m1Rule13(sub, qty)
    adj += m1Rule14(sub, qty)
    adj += m1Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M1Quote(1, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m1() {
    post("/m1/quote") {
        call.respond(calculate(call.receive<M1Request>()))
    }
}
