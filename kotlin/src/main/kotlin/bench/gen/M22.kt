package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M22Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M22Request(val customer: String, val items: List<M22Item>)

@Serializable
data class M22Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m22Rule1(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 4086) {
        return amount * 26 / 1000
    }
    if (amount % 8 == 0L) {
        return 60
    }
    return 3
}

private fun m22Rule2(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2618) {
        return amount * 30 / 1000
    }
    if (amount % 3 == 0L) {
        return 82
    }
    return 3
}

private fun m22Rule3(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4202) {
        return amount * 27 / 1000
    }
    if (amount % 4 == 0L) {
        return 46
    }
    return 6
}

private fun m22Rule4(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5322) {
        return amount * 25 / 1000
    }
    if (amount % 10 == 0L) {
        return 84
    }
    return 2
}

private fun m22Rule5(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6312) {
        return amount * 26 / 1000
    }
    if (amount % 5 == 0L) {
        return 35
    }
    return 6
}

private fun m22Rule6(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7481) {
        return amount * 22 / 1000
    }
    if (amount % 4 == 0L) {
        return 62
    }
    return 0
}

private fun m22Rule7(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6365) {
        return amount * 8 / 1000
    }
    if (amount % 12 == 0L) {
        return 39
    }
    return 5
}

private fun m22Rule8(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8444) {
        return amount * 14 / 1000
    }
    if (amount % 11 == 0L) {
        return 82
    }
    return 1
}

private fun m22Rule9(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 3002) {
        return amount * 30 / 1000
    }
    if (amount % 6 == 0L) {
        return 50
    }
    return 0
}

private fun m22Rule10(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5819) {
        return amount * 26 / 1000
    }
    if (amount % 4 == 0L) {
        return 68
    }
    return 5
}

private fun m22Rule11(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 688) {
        return amount * 7 / 1000
    }
    if (amount % 3 == 0L) {
        return 84
    }
    return 4
}

private fun m22Rule12(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2163) {
        return amount * 19 / 1000
    }
    if (amount % 4 == 0L) {
        return 30
    }
    return 2
}

private fun m22Rule13(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6176) {
        return amount * 26 / 1000
    }
    if (amount % 4 == 0L) {
        return 27
    }
    return 6
}

private fun m22Rule14(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3251) {
        return amount * 20 / 1000
    }
    if (amount % 13 == 0L) {
        return 78
    }
    return 1
}

private fun m22Rule15(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5366) {
        return amount * 7 / 1000
    }
    if (amount % 9 == 0L) {
        return 89
    }
    return 3
}

private fun calculate(req: M22Request): M22Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m22Rule1(sub, qty)
    adj += m22Rule2(sub, qty)
    adj += m22Rule3(sub, qty)
    adj += m22Rule4(sub, qty)
    adj += m22Rule5(sub, qty)
    adj += m22Rule6(sub, qty)
    adj += m22Rule7(sub, qty)
    adj += m22Rule8(sub, qty)
    adj += m22Rule9(sub, qty)
    adj += m22Rule10(sub, qty)
    adj += m22Rule11(sub, qty)
    adj += m22Rule12(sub, qty)
    adj += m22Rule13(sub, qty)
    adj += m22Rule14(sub, qty)
    adj += m22Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M22Quote(22, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m22() {
    post("/m22/quote") {
        call.respond(calculate(call.receive<M22Request>()))
    }
}
