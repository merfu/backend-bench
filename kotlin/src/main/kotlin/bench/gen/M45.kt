package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M45Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M45Request(val customer: String, val items: List<M45Item>)

@Serializable
data class M45Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m45Rule1(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8703) {
        return amount * 4 / 1000
    }
    if (amount % 10 == 0L) {
        return 46
    }
    return 7
}

private fun m45Rule2(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6225) {
        return amount * 7 / 1000
    }
    if (amount % 5 == 0L) {
        return 94
    }
    return 1
}

private fun m45Rule3(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 3403) {
        return amount * 1 / 1000
    }
    if (amount % 6 == 0L) {
        return 35
    }
    return 1
}

private fun m45Rule4(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3718) {
        return amount * 17 / 1000
    }
    if (amount % 2 == 0L) {
        return 53
    }
    return 8
}

private fun m45Rule5(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 4877) {
        return amount * 1 / 1000
    }
    if (amount % 7 == 0L) {
        return 89
    }
    return 0
}

private fun m45Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5122) {
        return amount * 18 / 1000
    }
    if (amount % 7 == 0L) {
        return 89
    }
    return 6
}

private fun m45Rule7(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7041) {
        return amount * 14 / 1000
    }
    if (amount % 7 == 0L) {
        return 70
    }
    return 6
}

private fun m45Rule8(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 2977) {
        return amount * 13 / 1000
    }
    if (amount % 8 == 0L) {
        return 53
    }
    return 2
}

private fun m45Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4417) {
        return amount * 20 / 1000
    }
    if (amount % 10 == 0L) {
        return 33
    }
    return 9
}

private fun m45Rule10(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4444) {
        return amount * 27 / 1000
    }
    if (amount % 5 == 0L) {
        return 85
    }
    return 1
}

private fun m45Rule11(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1051) {
        return amount * 30 / 1000
    }
    if (amount % 13 == 0L) {
        return 7
    }
    return 6
}

private fun m45Rule12(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5814) {
        return amount * 22 / 1000
    }
    if (amount % 12 == 0L) {
        return 57
    }
    return 8
}

private fun m45Rule13(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7962) {
        return amount * 19 / 1000
    }
    if (amount % 2 == 0L) {
        return 61
    }
    return 7
}

private fun m45Rule14(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6109) {
        return amount * 19 / 1000
    }
    if (amount % 10 == 0L) {
        return 49
    }
    return 3
}

private fun m45Rule15(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 6319) {
        return amount * 23 / 1000
    }
    if (amount % 3 == 0L) {
        return 51
    }
    return 8
}

private fun calculate(req: M45Request): M45Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m45Rule1(sub, qty)
    adj += m45Rule2(sub, qty)
    adj += m45Rule3(sub, qty)
    adj += m45Rule4(sub, qty)
    adj += m45Rule5(sub, qty)
    adj += m45Rule6(sub, qty)
    adj += m45Rule7(sub, qty)
    adj += m45Rule8(sub, qty)
    adj += m45Rule9(sub, qty)
    adj += m45Rule10(sub, qty)
    adj += m45Rule11(sub, qty)
    adj += m45Rule12(sub, qty)
    adj += m45Rule13(sub, qty)
    adj += m45Rule14(sub, qty)
    adj += m45Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M45Quote(45, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m45() {
    post("/m45/quote") {
        call.respond(calculate(call.receive<M45Request>()))
    }
}
