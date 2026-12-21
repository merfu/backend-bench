package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M12Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M12Request(val customer: String, val items: List<M12Item>)

@Serializable
data class M12Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m12Rule1(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 1800) {
        return amount * 30 / 1000
    }
    if (amount % 4 == 0L) {
        return 43
    }
    return 3
}

private fun m12Rule2(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8161) {
        return amount * 2 / 1000
    }
    if (amount % 6 == 0L) {
        return 86
    }
    return 6
}

private fun m12Rule3(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 5934) {
        return amount * 15 / 1000
    }
    if (amount % 4 == 0L) {
        return 14
    }
    return 0
}

private fun m12Rule4(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5084) {
        return amount * 3 / 1000
    }
    if (amount % 7 == 0L) {
        return 54
    }
    return 1
}

private fun m12Rule5(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3898) {
        return amount * 13 / 1000
    }
    if (amount % 7 == 0L) {
        return 99
    }
    return 4
}

private fun m12Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1937) {
        return amount * 2 / 1000
    }
    if (amount % 13 == 0L) {
        return 61
    }
    return 3
}

private fun m12Rule7(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7812) {
        return amount * 7 / 1000
    }
    if (amount % 7 == 0L) {
        return 47
    }
    return 7
}

private fun m12Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7230) {
        return amount * 8 / 1000
    }
    if (amount % 12 == 0L) {
        return 99
    }
    return 6
}

private fun m12Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6653) {
        return amount * 2 / 1000
    }
    if (amount % 9 == 0L) {
        return 9
    }
    return 0
}

private fun m12Rule10(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 3693) {
        return amount * 24 / 1000
    }
    if (amount % 3 == 0L) {
        return 78
    }
    return 5
}

private fun m12Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 4961) {
        return amount * 11 / 1000
    }
    if (amount % 11 == 0L) {
        return 6
    }
    return 4
}

private fun m12Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 5015) {
        return amount * 10 / 1000
    }
    if (amount % 2 == 0L) {
        return 93
    }
    return 9
}

private fun m12Rule13(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 897) {
        return amount * 27 / 1000
    }
    if (amount % 5 == 0L) {
        return 14
    }
    return 7
}

private fun m12Rule14(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6832) {
        return amount * 26 / 1000
    }
    if (amount % 6 == 0L) {
        return 56
    }
    return 7
}

private fun m12Rule15(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 8635) {
        return amount * 6 / 1000
    }
    if (amount % 2 == 0L) {
        return 95
    }
    return 4
}

private fun calculate(req: M12Request): M12Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m12Rule1(sub, qty)
    adj += m12Rule2(sub, qty)
    adj += m12Rule3(sub, qty)
    adj += m12Rule4(sub, qty)
    adj += m12Rule5(sub, qty)
    adj += m12Rule6(sub, qty)
    adj += m12Rule7(sub, qty)
    adj += m12Rule8(sub, qty)
    adj += m12Rule9(sub, qty)
    adj += m12Rule10(sub, qty)
    adj += m12Rule11(sub, qty)
    adj += m12Rule12(sub, qty)
    adj += m12Rule13(sub, qty)
    adj += m12Rule14(sub, qty)
    adj += m12Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M12Quote(12, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m12() {
    post("/m12/quote") {
        call.respond(calculate(call.receive<M12Request>()))
    }
}
