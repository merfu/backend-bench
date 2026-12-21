package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M46Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M46Request(val customer: String, val items: List<M46Item>)

@Serializable
data class M46Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m46Rule1(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5777) {
        return amount * 3 / 1000
    }
    if (amount % 12 == 0L) {
        return 70
    }
    return 3
}

private fun m46Rule2(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 4797) {
        return amount * 30 / 1000
    }
    if (amount % 9 == 0L) {
        return 93
    }
    return 5
}

private fun m46Rule3(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8308) {
        return amount * 19 / 1000
    }
    if (amount % 5 == 0L) {
        return 19
    }
    return 1
}

private fun m46Rule4(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6465) {
        return amount * 17 / 1000
    }
    if (amount % 5 == 0L) {
        return 68
    }
    return 2
}

private fun m46Rule5(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 4409) {
        return amount * 22 / 1000
    }
    if (amount % 4 == 0L) {
        return 20
    }
    return 7
}

private fun m46Rule6(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 1208) {
        return amount * 11 / 1000
    }
    if (amount % 8 == 0L) {
        return 47
    }
    return 6
}

private fun m46Rule7(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 7217) {
        return amount * 5 / 1000
    }
    if (amount % 13 == 0L) {
        return 33
    }
    return 6
}

private fun m46Rule8(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6476) {
        return amount * 12 / 1000
    }
    if (amount % 12 == 0L) {
        return 67
    }
    return 8
}

private fun m46Rule9(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7918) {
        return amount * 22 / 1000
    }
    if (amount % 3 == 0L) {
        return 36
    }
    return 6
}

private fun m46Rule10(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7810) {
        return amount * 23 / 1000
    }
    if (amount % 3 == 0L) {
        return 58
    }
    return 7
}

private fun m46Rule11(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8976) {
        return amount * 5 / 1000
    }
    if (amount % 2 == 0L) {
        return 88
    }
    return 2
}

private fun m46Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8508) {
        return amount * 17 / 1000
    }
    if (amount % 12 == 0L) {
        return 31
    }
    return 9
}

private fun m46Rule13(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 6072) {
        return amount * 26 / 1000
    }
    if (amount % 8 == 0L) {
        return 33
    }
    return 0
}

private fun m46Rule14(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3790) {
        return amount * 1 / 1000
    }
    if (amount % 11 == 0L) {
        return 34
    }
    return 0
}

private fun m46Rule15(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 5522) {
        return amount * 23 / 1000
    }
    if (amount % 10 == 0L) {
        return 36
    }
    return 5
}

private fun calculate(req: M46Request): M46Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m46Rule1(sub, qty)
    adj += m46Rule2(sub, qty)
    adj += m46Rule3(sub, qty)
    adj += m46Rule4(sub, qty)
    adj += m46Rule5(sub, qty)
    adj += m46Rule6(sub, qty)
    adj += m46Rule7(sub, qty)
    adj += m46Rule8(sub, qty)
    adj += m46Rule9(sub, qty)
    adj += m46Rule10(sub, qty)
    adj += m46Rule11(sub, qty)
    adj += m46Rule12(sub, qty)
    adj += m46Rule13(sub, qty)
    adj += m46Rule14(sub, qty)
    adj += m46Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M46Quote(46, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m46() {
    post("/m46/quote") {
        call.respond(calculate(call.receive<M46Request>()))
    }
}
