package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M50Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M50Request(val customer: String, val items: List<M50Item>)

@Serializable
data class M50Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m50Rule1(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2023) {
        return amount * 7 / 1000
    }
    if (amount % 9 == 0L) {
        return 36
    }
    return 4
}

private fun m50Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1948) {
        return amount * 7 / 1000
    }
    if (amount % 4 == 0L) {
        return 61
    }
    return 4
}

private fun m50Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5412) {
        return amount * 2 / 1000
    }
    if (amount % 11 == 0L) {
        return 77
    }
    return 1
}

private fun m50Rule4(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6140) {
        return amount * 7 / 1000
    }
    if (amount % 4 == 0L) {
        return 85
    }
    return 4
}

private fun m50Rule5(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3317) {
        return amount * 11 / 1000
    }
    if (amount % 7 == 0L) {
        return 58
    }
    return 7
}

private fun m50Rule6(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5899) {
        return amount * 24 / 1000
    }
    if (amount % 7 == 0L) {
        return 23
    }
    return 1
}

private fun m50Rule7(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1637) {
        return amount * 24 / 1000
    }
    if (amount % 10 == 0L) {
        return 59
    }
    return 1
}

private fun m50Rule8(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2350) {
        return amount * 26 / 1000
    }
    if (amount % 4 == 0L) {
        return 77
    }
    return 6
}

private fun m50Rule9(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1088) {
        return amount * 2 / 1000
    }
    if (amount % 2 == 0L) {
        return 66
    }
    return 9
}

private fun m50Rule10(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 7266) {
        return amount * 21 / 1000
    }
    if (amount % 13 == 0L) {
        return 17
    }
    return 6
}

private fun m50Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 1749) {
        return amount * 12 / 1000
    }
    if (amount % 13 == 0L) {
        return 85
    }
    return 2
}

private fun m50Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 3280) {
        return amount * 22 / 1000
    }
    if (amount % 3 == 0L) {
        return 43
    }
    return 0
}

private fun m50Rule13(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5470) {
        return amount * 5 / 1000
    }
    if (amount % 6 == 0L) {
        return 13
    }
    return 1
}

private fun m50Rule14(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2418) {
        return amount * 5 / 1000
    }
    if (amount % 9 == 0L) {
        return 35
    }
    return 8
}

private fun m50Rule15(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2426) {
        return amount * 11 / 1000
    }
    if (amount % 9 == 0L) {
        return 32
    }
    return 2
}

private fun calculate(req: M50Request): M50Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m50Rule1(sub, qty)
    adj += m50Rule2(sub, qty)
    adj += m50Rule3(sub, qty)
    adj += m50Rule4(sub, qty)
    adj += m50Rule5(sub, qty)
    adj += m50Rule6(sub, qty)
    adj += m50Rule7(sub, qty)
    adj += m50Rule8(sub, qty)
    adj += m50Rule9(sub, qty)
    adj += m50Rule10(sub, qty)
    adj += m50Rule11(sub, qty)
    adj += m50Rule12(sub, qty)
    adj += m50Rule13(sub, qty)
    adj += m50Rule14(sub, qty)
    adj += m50Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M50Quote(50, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m50() {
    post("/m50/quote") {
        call.respond(calculate(call.receive<M50Request>()))
    }
}
