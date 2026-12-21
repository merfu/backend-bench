package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M34Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M34Request(val customer: String, val items: List<M34Item>)

@Serializable
data class M34Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m34Rule1(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 1038) {
        return amount * 9 / 1000
    }
    if (amount % 12 == 0L) {
        return 13
    }
    return 9
}

private fun m34Rule2(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6216) {
        return amount * 7 / 1000
    }
    if (amount % 9 == 0L) {
        return 80
    }
    return 6
}

private fun m34Rule3(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1395) {
        return amount * 8 / 1000
    }
    if (amount % 8 == 0L) {
        return 75
    }
    return 0
}

private fun m34Rule4(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1394) {
        return amount * 20 / 1000
    }
    if (amount % 5 == 0L) {
        return 32
    }
    return 3
}

private fun m34Rule5(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3111) {
        return amount * 30 / 1000
    }
    if (amount % 11 == 0L) {
        return 23
    }
    return 5
}

private fun m34Rule6(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7961) {
        return amount * 10 / 1000
    }
    if (amount % 8 == 0L) {
        return 78
    }
    return 4
}

private fun m34Rule7(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1606) {
        return amount * 8 / 1000
    }
    if (amount % 12 == 0L) {
        return 50
    }
    return 9
}

private fun m34Rule8(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7274) {
        return amount * 10 / 1000
    }
    if (amount % 8 == 0L) {
        return 92
    }
    return 7
}

private fun m34Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4487) {
        return amount * 3 / 1000
    }
    if (amount % 4 == 0L) {
        return 22
    }
    return 5
}

private fun m34Rule10(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 3556) {
        return amount * 1 / 1000
    }
    if (amount % 6 == 0L) {
        return 51
    }
    return 8
}

private fun m34Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2382) {
        return amount * 11 / 1000
    }
    if (amount % 10 == 0L) {
        return 50
    }
    return 5
}

private fun m34Rule12(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1572) {
        return amount * 4 / 1000
    }
    if (amount % 8 == 0L) {
        return 45
    }
    return 8
}

private fun m34Rule13(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6846) {
        return amount * 7 / 1000
    }
    if (amount % 9 == 0L) {
        return 37
    }
    return 5
}

private fun m34Rule14(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7636) {
        return amount * 2 / 1000
    }
    if (amount % 6 == 0L) {
        return 86
    }
    return 0
}

private fun m34Rule15(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 3054) {
        return amount * 8 / 1000
    }
    if (amount % 13 == 0L) {
        return 17
    }
    return 1
}

private fun calculate(req: M34Request): M34Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m34Rule1(sub, qty)
    adj += m34Rule2(sub, qty)
    adj += m34Rule3(sub, qty)
    adj += m34Rule4(sub, qty)
    adj += m34Rule5(sub, qty)
    adj += m34Rule6(sub, qty)
    adj += m34Rule7(sub, qty)
    adj += m34Rule8(sub, qty)
    adj += m34Rule9(sub, qty)
    adj += m34Rule10(sub, qty)
    adj += m34Rule11(sub, qty)
    adj += m34Rule12(sub, qty)
    adj += m34Rule13(sub, qty)
    adj += m34Rule14(sub, qty)
    adj += m34Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M34Quote(34, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m34() {
    post("/m34/quote") {
        call.respond(calculate(call.receive<M34Request>()))
    }
}
