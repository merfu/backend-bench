package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M21Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M21Request(val customer: String, val items: List<M21Item>)

@Serializable
data class M21Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m21Rule1(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4244) {
        return amount * 22 / 1000
    }
    if (amount % 13 == 0L) {
        return 84
    }
    return 9
}

private fun m21Rule2(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 3473) {
        return amount * 21 / 1000
    }
    if (amount % 3 == 0L) {
        return 59
    }
    return 6
}

private fun m21Rule3(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 4756) {
        return amount * 21 / 1000
    }
    if (amount % 13 == 0L) {
        return 13
    }
    return 6
}

private fun m21Rule4(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7055) {
        return amount * 23 / 1000
    }
    if (amount % 13 == 0L) {
        return 81
    }
    return 2
}

private fun m21Rule5(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7439) {
        return amount * 16 / 1000
    }
    if (amount % 9 == 0L) {
        return 3
    }
    return 9
}

private fun m21Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 8991) {
        return amount * 22 / 1000
    }
    if (amount % 12 == 0L) {
        return 24
    }
    return 5
}

private fun m21Rule7(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6868) {
        return amount * 27 / 1000
    }
    if (amount % 9 == 0L) {
        return 14
    }
    return 0
}

private fun m21Rule8(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 4069) {
        return amount * 6 / 1000
    }
    if (amount % 13 == 0L) {
        return 26
    }
    return 8
}

private fun m21Rule9(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 2156) {
        return amount * 28 / 1000
    }
    if (amount % 11 == 0L) {
        return 59
    }
    return 8
}

private fun m21Rule10(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 8294) {
        return amount * 17 / 1000
    }
    if (amount % 2 == 0L) {
        return 82
    }
    return 5
}

private fun m21Rule11(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6117) {
        return amount * 14 / 1000
    }
    if (amount % 13 == 0L) {
        return 59
    }
    return 3
}

private fun m21Rule12(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 6930) {
        return amount * 17 / 1000
    }
    if (amount % 3 == 0L) {
        return 94
    }
    return 9
}

private fun m21Rule13(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 1427) {
        return amount * 9 / 1000
    }
    if (amount % 6 == 0L) {
        return 49
    }
    return 6
}

private fun m21Rule14(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 718) {
        return amount * 3 / 1000
    }
    if (amount % 8 == 0L) {
        return 54
    }
    return 5
}

private fun m21Rule15(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2290) {
        return amount * 8 / 1000
    }
    if (amount % 6 == 0L) {
        return 95
    }
    return 6
}

private fun calculate(req: M21Request): M21Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m21Rule1(sub, qty)
    adj += m21Rule2(sub, qty)
    adj += m21Rule3(sub, qty)
    adj += m21Rule4(sub, qty)
    adj += m21Rule5(sub, qty)
    adj += m21Rule6(sub, qty)
    adj += m21Rule7(sub, qty)
    adj += m21Rule8(sub, qty)
    adj += m21Rule9(sub, qty)
    adj += m21Rule10(sub, qty)
    adj += m21Rule11(sub, qty)
    adj += m21Rule12(sub, qty)
    adj += m21Rule13(sub, qty)
    adj += m21Rule14(sub, qty)
    adj += m21Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M21Quote(21, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m21() {
    post("/m21/quote") {
        call.respond(calculate(call.receive<M21Request>()))
    }
}
