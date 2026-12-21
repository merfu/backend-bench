package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M16Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M16Request(val customer: String, val items: List<M16Item>)

@Serializable
data class M16Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m16Rule1(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1587) {
        return amount * 20 / 1000
    }
    if (amount % 13 == 0L) {
        return 89
    }
    return 1
}

private fun m16Rule2(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2656) {
        return amount * 29 / 1000
    }
    if (amount % 9 == 0L) {
        return 37
    }
    return 2
}

private fun m16Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1573) {
        return amount * 27 / 1000
    }
    if (amount % 7 == 0L) {
        return 79
    }
    return 4
}

private fun m16Rule4(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 5805) {
        return amount * 29 / 1000
    }
    if (amount % 11 == 0L) {
        return 36
    }
    return 7
}

private fun m16Rule5(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4664) {
        return amount * 17 / 1000
    }
    if (amount % 9 == 0L) {
        return 27
    }
    return 9
}

private fun m16Rule6(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 8790) {
        return amount * 8 / 1000
    }
    if (amount % 7 == 0L) {
        return 48
    }
    return 0
}

private fun m16Rule7(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 3483) {
        return amount * 13 / 1000
    }
    if (amount % 4 == 0L) {
        return 82
    }
    return 4
}

private fun m16Rule8(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 6674) {
        return amount * 6 / 1000
    }
    if (amount % 6 == 0L) {
        return 15
    }
    return 8
}

private fun m16Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6394) {
        return amount * 28 / 1000
    }
    if (amount % 9 == 0L) {
        return 72
    }
    return 8
}

private fun m16Rule10(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 4629) {
        return amount * 18 / 1000
    }
    if (amount % 12 == 0L) {
        return 51
    }
    return 5
}

private fun m16Rule11(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6656) {
        return amount * 12 / 1000
    }
    if (amount % 11 == 0L) {
        return 19
    }
    return 5
}

private fun m16Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 1833) {
        return amount * 15 / 1000
    }
    if (amount % 5 == 0L) {
        return 23
    }
    return 9
}

private fun m16Rule13(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 5355) {
        return amount * 27 / 1000
    }
    if (amount % 10 == 0L) {
        return 33
    }
    return 4
}

private fun m16Rule14(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 529) {
        return amount * 24 / 1000
    }
    if (amount % 2 == 0L) {
        return 29
    }
    return 2
}

private fun m16Rule15(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7581) {
        return amount * 14 / 1000
    }
    if (amount % 10 == 0L) {
        return 47
    }
    return 0
}

private fun calculate(req: M16Request): M16Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m16Rule1(sub, qty)
    adj += m16Rule2(sub, qty)
    adj += m16Rule3(sub, qty)
    adj += m16Rule4(sub, qty)
    adj += m16Rule5(sub, qty)
    adj += m16Rule6(sub, qty)
    adj += m16Rule7(sub, qty)
    adj += m16Rule8(sub, qty)
    adj += m16Rule9(sub, qty)
    adj += m16Rule10(sub, qty)
    adj += m16Rule11(sub, qty)
    adj += m16Rule12(sub, qty)
    adj += m16Rule13(sub, qty)
    adj += m16Rule14(sub, qty)
    adj += m16Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M16Quote(16, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m16() {
    post("/m16/quote") {
        call.respond(calculate(call.receive<M16Request>()))
    }
}
