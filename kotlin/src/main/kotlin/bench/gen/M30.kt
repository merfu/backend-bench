package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M30Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M30Request(val customer: String, val items: List<M30Item>)

@Serializable
data class M30Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m30Rule1(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8704) {
        return amount * 25 / 1000
    }
    if (amount % 6 == 0L) {
        return 15
    }
    return 1
}

private fun m30Rule2(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 7146) {
        return amount * 29 / 1000
    }
    if (amount % 4 == 0L) {
        return 70
    }
    return 9
}

private fun m30Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4219) {
        return amount * 5 / 1000
    }
    if (amount % 12 == 0L) {
        return 74
    }
    return 7
}

private fun m30Rule4(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 3192) {
        return amount * 27 / 1000
    }
    if (amount % 2 == 0L) {
        return 82
    }
    return 6
}

private fun m30Rule5(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1093) {
        return amount * 13 / 1000
    }
    if (amount % 2 == 0L) {
        return 47
    }
    return 5
}

private fun m30Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4438) {
        return amount * 27 / 1000
    }
    if (amount % 7 == 0L) {
        return 92
    }
    return 6
}

private fun m30Rule7(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7063) {
        return amount * 28 / 1000
    }
    if (amount % 10 == 0L) {
        return 7
    }
    return 5
}

private fun m30Rule8(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2902) {
        return amount * 22 / 1000
    }
    if (amount % 7 == 0L) {
        return 32
    }
    return 6
}

private fun m30Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6470) {
        return amount * 4 / 1000
    }
    if (amount % 10 == 0L) {
        return 24
    }
    return 1
}

private fun m30Rule10(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7594) {
        return amount * 7 / 1000
    }
    if (amount % 10 == 0L) {
        return 86
    }
    return 0
}

private fun m30Rule11(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2784) {
        return amount * 14 / 1000
    }
    if (amount % 8 == 0L) {
        return 59
    }
    return 0
}

private fun m30Rule12(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1063) {
        return amount * 28 / 1000
    }
    if (amount % 12 == 0L) {
        return 80
    }
    return 4
}

private fun m30Rule13(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1086) {
        return amount * 20 / 1000
    }
    if (amount % 3 == 0L) {
        return 33
    }
    return 1
}

private fun m30Rule14(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 723) {
        return amount * 14 / 1000
    }
    if (amount % 5 == 0L) {
        return 6
    }
    return 4
}

private fun m30Rule15(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5503) {
        return amount * 12 / 1000
    }
    if (amount % 12 == 0L) {
        return 22
    }
    return 1
}

private fun calculate(req: M30Request): M30Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m30Rule1(sub, qty)
    adj += m30Rule2(sub, qty)
    adj += m30Rule3(sub, qty)
    adj += m30Rule4(sub, qty)
    adj += m30Rule5(sub, qty)
    adj += m30Rule6(sub, qty)
    adj += m30Rule7(sub, qty)
    adj += m30Rule8(sub, qty)
    adj += m30Rule9(sub, qty)
    adj += m30Rule10(sub, qty)
    adj += m30Rule11(sub, qty)
    adj += m30Rule12(sub, qty)
    adj += m30Rule13(sub, qty)
    adj += m30Rule14(sub, qty)
    adj += m30Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M30Quote(30, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m30() {
    post("/m30/quote") {
        call.respond(calculate(call.receive<M30Request>()))
    }
}
