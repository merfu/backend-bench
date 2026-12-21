package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M5Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M5Request(val customer: String, val items: List<M5Item>)

@Serializable
data class M5Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m5Rule1(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1511) {
        return amount * 11 / 1000
    }
    if (amount % 12 == 0L) {
        return 67
    }
    return 8
}

private fun m5Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8405) {
        return amount * 26 / 1000
    }
    if (amount % 3 == 0L) {
        return 72
    }
    return 0
}

private fun m5Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 3634) {
        return amount * 9 / 1000
    }
    if (amount % 2 == 0L) {
        return 99
    }
    return 1
}

private fun m5Rule4(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 7908) {
        return amount * 18 / 1000
    }
    if (amount % 2 == 0L) {
        return 98
    }
    return 1
}

private fun m5Rule5(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5834) {
        return amount * 20 / 1000
    }
    if (amount % 10 == 0L) {
        return 78
    }
    return 8
}

private fun m5Rule6(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5041) {
        return amount * 15 / 1000
    }
    if (amount % 10 == 0L) {
        return 69
    }
    return 7
}

private fun m5Rule7(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 4557) {
        return amount * 23 / 1000
    }
    if (amount % 10 == 0L) {
        return 34
    }
    return 8
}

private fun m5Rule8(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7832) {
        return amount * 5 / 1000
    }
    if (amount % 8 == 0L) {
        return 16
    }
    return 6
}

private fun m5Rule9(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5677) {
        return amount * 3 / 1000
    }
    if (amount % 12 == 0L) {
        return 31
    }
    return 6
}

private fun m5Rule10(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3984) {
        return amount * 22 / 1000
    }
    if (amount % 6 == 0L) {
        return 16
    }
    return 2
}

private fun m5Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2842) {
        return amount * 9 / 1000
    }
    if (amount % 4 == 0L) {
        return 60
    }
    return 3
}

private fun m5Rule12(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 7025) {
        return amount * 29 / 1000
    }
    if (amount % 9 == 0L) {
        return 21
    }
    return 3
}

private fun m5Rule13(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 7570) {
        return amount * 17 / 1000
    }
    if (amount % 8 == 0L) {
        return 44
    }
    return 6
}

private fun m5Rule14(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6342) {
        return amount * 11 / 1000
    }
    if (amount % 3 == 0L) {
        return 93
    }
    return 5
}

private fun m5Rule15(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6037) {
        return amount * 18 / 1000
    }
    if (amount % 9 == 0L) {
        return 57
    }
    return 0
}

private fun calculate(req: M5Request): M5Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m5Rule1(sub, qty)
    adj += m5Rule2(sub, qty)
    adj += m5Rule3(sub, qty)
    adj += m5Rule4(sub, qty)
    adj += m5Rule5(sub, qty)
    adj += m5Rule6(sub, qty)
    adj += m5Rule7(sub, qty)
    adj += m5Rule8(sub, qty)
    adj += m5Rule9(sub, qty)
    adj += m5Rule10(sub, qty)
    adj += m5Rule11(sub, qty)
    adj += m5Rule12(sub, qty)
    adj += m5Rule13(sub, qty)
    adj += m5Rule14(sub, qty)
    adj += m5Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M5Quote(5, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m5() {
    post("/m5/quote") {
        call.respond(calculate(call.receive<M5Request>()))
    }
}
