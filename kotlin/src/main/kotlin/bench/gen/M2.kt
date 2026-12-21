package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M2Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M2Request(val customer: String, val items: List<M2Item>)

@Serializable
data class M2Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m2Rule1(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5640) {
        return amount * 11 / 1000
    }
    if (amount % 13 == 0L) {
        return 45
    }
    return 9
}

private fun m2Rule2(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 7974) {
        return amount * 3 / 1000
    }
    if (amount % 3 == 0L) {
        return 35
    }
    return 7
}

private fun m2Rule3(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1494) {
        return amount * 24 / 1000
    }
    if (amount % 13 == 0L) {
        return 40
    }
    return 9
}

private fun m2Rule4(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5162) {
        return amount * 23 / 1000
    }
    if (amount % 8 == 0L) {
        return 86
    }
    return 5
}

private fun m2Rule5(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 8064) {
        return amount * 12 / 1000
    }
    if (amount % 4 == 0L) {
        return 79
    }
    return 1
}

private fun m2Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1465) {
        return amount * 7 / 1000
    }
    if (amount % 6 == 0L) {
        return 17
    }
    return 3
}

private fun m2Rule7(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 6905) {
        return amount * 30 / 1000
    }
    if (amount % 9 == 0L) {
        return 11
    }
    return 2
}

private fun m2Rule8(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 7080) {
        return amount * 18 / 1000
    }
    if (amount % 6 == 0L) {
        return 18
    }
    return 6
}

private fun m2Rule9(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5061) {
        return amount * 23 / 1000
    }
    if (amount % 8 == 0L) {
        return 46
    }
    return 6
}

private fun m2Rule10(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2972) {
        return amount * 3 / 1000
    }
    if (amount % 4 == 0L) {
        return 20
    }
    return 3
}

private fun m2Rule11(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 697) {
        return amount * 16 / 1000
    }
    if (amount % 11 == 0L) {
        return 24
    }
    return 4
}

private fun m2Rule12(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 567) {
        return amount * 5 / 1000
    }
    if (amount % 8 == 0L) {
        return 69
    }
    return 5
}

private fun m2Rule13(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2556) {
        return amount * 23 / 1000
    }
    if (amount % 10 == 0L) {
        return 80
    }
    return 0
}

private fun m2Rule14(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6928) {
        return amount * 13 / 1000
    }
    if (amount % 8 == 0L) {
        return 51
    }
    return 1
}

private fun m2Rule15(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 7060) {
        return amount * 2 / 1000
    }
    if (amount % 5 == 0L) {
        return 9
    }
    return 3
}

private fun calculate(req: M2Request): M2Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m2Rule1(sub, qty)
    adj += m2Rule2(sub, qty)
    adj += m2Rule3(sub, qty)
    adj += m2Rule4(sub, qty)
    adj += m2Rule5(sub, qty)
    adj += m2Rule6(sub, qty)
    adj += m2Rule7(sub, qty)
    adj += m2Rule8(sub, qty)
    adj += m2Rule9(sub, qty)
    adj += m2Rule10(sub, qty)
    adj += m2Rule11(sub, qty)
    adj += m2Rule12(sub, qty)
    adj += m2Rule13(sub, qty)
    adj += m2Rule14(sub, qty)
    adj += m2Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M2Quote(2, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m2() {
    post("/m2/quote") {
        call.respond(calculate(call.receive<M2Request>()))
    }
}
