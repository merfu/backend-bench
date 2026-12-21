package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M28Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M28Request(val customer: String, val items: List<M28Item>)

@Serializable
data class M28Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m28Rule1(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2839) {
        return amount * 11 / 1000
    }
    if (amount % 5 == 0L) {
        return 95
    }
    return 0
}

private fun m28Rule2(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 7895) {
        return amount * 18 / 1000
    }
    if (amount % 4 == 0L) {
        return 57
    }
    return 2
}

private fun m28Rule3(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7352) {
        return amount * 14 / 1000
    }
    if (amount % 5 == 0L) {
        return 20
    }
    return 0
}

private fun m28Rule4(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5358) {
        return amount * 11 / 1000
    }
    if (amount % 4 == 0L) {
        return 34
    }
    return 7
}

private fun m28Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5711) {
        return amount * 15 / 1000
    }
    if (amount % 9 == 0L) {
        return 15
    }
    return 2
}

private fun m28Rule6(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1431) {
        return amount * 21 / 1000
    }
    if (amount % 12 == 0L) {
        return 28
    }
    return 8
}

private fun m28Rule7(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5189) {
        return amount * 4 / 1000
    }
    if (amount % 6 == 0L) {
        return 97
    }
    return 3
}

private fun m28Rule8(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7578) {
        return amount * 9 / 1000
    }
    if (amount % 5 == 0L) {
        return 31
    }
    return 1
}

private fun m28Rule9(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 5241) {
        return amount * 14 / 1000
    }
    if (amount % 4 == 0L) {
        return 8
    }
    return 4
}

private fun m28Rule10(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 762) {
        return amount * 15 / 1000
    }
    if (amount % 10 == 0L) {
        return 44
    }
    return 8
}

private fun m28Rule11(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 7758) {
        return amount * 1 / 1000
    }
    if (amount % 10 == 0L) {
        return 37
    }
    return 2
}

private fun m28Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7631) {
        return amount * 2 / 1000
    }
    if (amount % 8 == 0L) {
        return 28
    }
    return 4
}

private fun m28Rule13(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2762) {
        return amount * 27 / 1000
    }
    if (amount % 4 == 0L) {
        return 67
    }
    return 3
}

private fun m28Rule14(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 3722) {
        return amount * 20 / 1000
    }
    if (amount % 3 == 0L) {
        return 12
    }
    return 9
}

private fun m28Rule15(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4987) {
        return amount * 6 / 1000
    }
    if (amount % 5 == 0L) {
        return 18
    }
    return 9
}

private fun calculate(req: M28Request): M28Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m28Rule1(sub, qty)
    adj += m28Rule2(sub, qty)
    adj += m28Rule3(sub, qty)
    adj += m28Rule4(sub, qty)
    adj += m28Rule5(sub, qty)
    adj += m28Rule6(sub, qty)
    adj += m28Rule7(sub, qty)
    adj += m28Rule8(sub, qty)
    adj += m28Rule9(sub, qty)
    adj += m28Rule10(sub, qty)
    adj += m28Rule11(sub, qty)
    adj += m28Rule12(sub, qty)
    adj += m28Rule13(sub, qty)
    adj += m28Rule14(sub, qty)
    adj += m28Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M28Quote(28, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m28() {
    post("/m28/quote") {
        call.respond(calculate(call.receive<M28Request>()))
    }
}
