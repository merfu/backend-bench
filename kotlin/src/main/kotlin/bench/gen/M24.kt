package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M24Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M24Request(val customer: String, val items: List<M24Item>)

@Serializable
data class M24Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m24Rule1(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 1934) {
        return amount * 26 / 1000
    }
    if (amount % 2 == 0L) {
        return 52
    }
    return 8
}

private fun m24Rule2(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1314) {
        return amount * 13 / 1000
    }
    if (amount % 6 == 0L) {
        return 14
    }
    return 0
}

private fun m24Rule3(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3611) {
        return amount * 27 / 1000
    }
    if (amount % 9 == 0L) {
        return 78
    }
    return 0
}

private fun m24Rule4(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6661) {
        return amount * 20 / 1000
    }
    if (amount % 4 == 0L) {
        return 81
    }
    return 9
}

private fun m24Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3981) {
        return amount * 2 / 1000
    }
    if (amount % 12 == 0L) {
        return 82
    }
    return 7
}

private fun m24Rule6(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2160) {
        return amount * 22 / 1000
    }
    if (amount % 4 == 0L) {
        return 5
    }
    return 6
}

private fun m24Rule7(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 719) {
        return amount * 12 / 1000
    }
    if (amount % 4 == 0L) {
        return 40
    }
    return 8
}

private fun m24Rule8(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5448) {
        return amount * 6 / 1000
    }
    if (amount % 8 == 0L) {
        return 5
    }
    return 5
}

private fun m24Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7556) {
        return amount * 19 / 1000
    }
    if (amount % 12 == 0L) {
        return 75
    }
    return 0
}

private fun m24Rule10(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1145) {
        return amount * 27 / 1000
    }
    if (amount % 3 == 0L) {
        return 54
    }
    return 9
}

private fun m24Rule11(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 7814) {
        return amount * 3 / 1000
    }
    if (amount % 2 == 0L) {
        return 88
    }
    return 6
}

private fun m24Rule12(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8289) {
        return amount * 25 / 1000
    }
    if (amount % 8 == 0L) {
        return 71
    }
    return 1
}

private fun m24Rule13(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 8236) {
        return amount * 7 / 1000
    }
    if (amount % 4 == 0L) {
        return 81
    }
    return 0
}

private fun m24Rule14(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 578) {
        return amount * 1 / 1000
    }
    if (amount % 12 == 0L) {
        return 86
    }
    return 1
}

private fun m24Rule15(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 4075) {
        return amount * 28 / 1000
    }
    if (amount % 3 == 0L) {
        return 17
    }
    return 7
}

private fun calculate(req: M24Request): M24Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m24Rule1(sub, qty)
    adj += m24Rule2(sub, qty)
    adj += m24Rule3(sub, qty)
    adj += m24Rule4(sub, qty)
    adj += m24Rule5(sub, qty)
    adj += m24Rule6(sub, qty)
    adj += m24Rule7(sub, qty)
    adj += m24Rule8(sub, qty)
    adj += m24Rule9(sub, qty)
    adj += m24Rule10(sub, qty)
    adj += m24Rule11(sub, qty)
    adj += m24Rule12(sub, qty)
    adj += m24Rule13(sub, qty)
    adj += m24Rule14(sub, qty)
    adj += m24Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M24Quote(24, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m24() {
    post("/m24/quote") {
        call.respond(calculate(call.receive<M24Request>()))
    }
}
