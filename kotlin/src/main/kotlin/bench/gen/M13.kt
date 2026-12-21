package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M13Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M13Request(val customer: String, val items: List<M13Item>)

@Serializable
data class M13Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m13Rule1(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4368) {
        return amount * 11 / 1000
    }
    if (amount % 7 == 0L) {
        return 59
    }
    return 5
}

private fun m13Rule2(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 8886) {
        return amount * 7 / 1000
    }
    if (amount % 8 == 0L) {
        return 97
    }
    return 2
}

private fun m13Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7180) {
        return amount * 3 / 1000
    }
    if (amount % 12 == 0L) {
        return 5
    }
    return 7
}

private fun m13Rule4(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5837) {
        return amount * 6 / 1000
    }
    if (amount % 8 == 0L) {
        return 14
    }
    return 1
}

private fun m13Rule5(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1877) {
        return amount * 7 / 1000
    }
    if (amount % 3 == 0L) {
        return 54
    }
    return 7
}

private fun m13Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 3337) {
        return amount * 8 / 1000
    }
    if (amount % 4 == 0L) {
        return 54
    }
    return 7
}

private fun m13Rule7(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2485) {
        return amount * 25 / 1000
    }
    if (amount % 6 == 0L) {
        return 38
    }
    return 4
}

private fun m13Rule8(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6610) {
        return amount * 9 / 1000
    }
    if (amount % 13 == 0L) {
        return 34
    }
    return 3
}

private fun m13Rule9(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4553) {
        return amount * 6 / 1000
    }
    if (amount % 5 == 0L) {
        return 31
    }
    return 2
}

private fun m13Rule10(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 3584) {
        return amount * 11 / 1000
    }
    if (amount % 3 == 0L) {
        return 51
    }
    return 4
}

private fun m13Rule11(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 8812) {
        return amount * 17 / 1000
    }
    if (amount % 5 == 0L) {
        return 84
    }
    return 1
}

private fun m13Rule12(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1106) {
        return amount * 4 / 1000
    }
    if (amount % 2 == 0L) {
        return 61
    }
    return 3
}

private fun m13Rule13(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6625) {
        return amount * 2 / 1000
    }
    if (amount % 6 == 0L) {
        return 30
    }
    return 1
}

private fun m13Rule14(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3605) {
        return amount * 20 / 1000
    }
    if (amount % 11 == 0L) {
        return 25
    }
    return 1
}

private fun m13Rule15(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8899) {
        return amount * 28 / 1000
    }
    if (amount % 4 == 0L) {
        return 58
    }
    return 9
}

private fun calculate(req: M13Request): M13Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m13Rule1(sub, qty)
    adj += m13Rule2(sub, qty)
    adj += m13Rule3(sub, qty)
    adj += m13Rule4(sub, qty)
    adj += m13Rule5(sub, qty)
    adj += m13Rule6(sub, qty)
    adj += m13Rule7(sub, qty)
    adj += m13Rule8(sub, qty)
    adj += m13Rule9(sub, qty)
    adj += m13Rule10(sub, qty)
    adj += m13Rule11(sub, qty)
    adj += m13Rule12(sub, qty)
    adj += m13Rule13(sub, qty)
    adj += m13Rule14(sub, qty)
    adj += m13Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M13Quote(13, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m13() {
    post("/m13/quote") {
        call.respond(calculate(call.receive<M13Request>()))
    }
}
