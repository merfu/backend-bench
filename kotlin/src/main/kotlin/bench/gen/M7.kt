package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M7Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M7Request(val customer: String, val items: List<M7Item>)

@Serializable
data class M7Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m7Rule1(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4261) {
        return amount * 11 / 1000
    }
    if (amount % 5 == 0L) {
        return 91
    }
    return 2
}

private fun m7Rule2(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 6194) {
        return amount * 2 / 1000
    }
    if (amount % 4 == 0L) {
        return 2
    }
    return 1
}

private fun m7Rule3(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7557) {
        return amount * 6 / 1000
    }
    if (amount % 2 == 0L) {
        return 11
    }
    return 6
}

private fun m7Rule4(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5119) {
        return amount * 20 / 1000
    }
    if (amount % 5 == 0L) {
        return 89
    }
    return 4
}

private fun m7Rule5(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 8027) {
        return amount * 6 / 1000
    }
    if (amount % 4 == 0L) {
        return 35
    }
    return 7
}

private fun m7Rule6(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4812) {
        return amount * 12 / 1000
    }
    if (amount % 7 == 0L) {
        return 71
    }
    return 5
}

private fun m7Rule7(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1064) {
        return amount * 29 / 1000
    }
    if (amount % 6 == 0L) {
        return 28
    }
    return 5
}

private fun m7Rule8(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 517) {
        return amount * 11 / 1000
    }
    if (amount % 8 == 0L) {
        return 11
    }
    return 7
}

private fun m7Rule9(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 8737) {
        return amount * 21 / 1000
    }
    if (amount % 5 == 0L) {
        return 32
    }
    return 8
}

private fun m7Rule10(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1988) {
        return amount * 9 / 1000
    }
    if (amount % 3 == 0L) {
        return 19
    }
    return 6
}

private fun m7Rule11(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6954) {
        return amount * 1 / 1000
    }
    if (amount % 6 == 0L) {
        return 39
    }
    return 3
}

private fun m7Rule12(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 3043) {
        return amount * 22 / 1000
    }
    if (amount % 13 == 0L) {
        return 77
    }
    return 6
}

private fun m7Rule13(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8596) {
        return amount * 5 / 1000
    }
    if (amount % 6 == 0L) {
        return 93
    }
    return 9
}

private fun m7Rule14(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 1217) {
        return amount * 27 / 1000
    }
    if (amount % 13 == 0L) {
        return 66
    }
    return 6
}

private fun m7Rule15(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2782) {
        return amount * 30 / 1000
    }
    if (amount % 10 == 0L) {
        return 97
    }
    return 8
}

private fun calculate(req: M7Request): M7Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m7Rule1(sub, qty)
    adj += m7Rule2(sub, qty)
    adj += m7Rule3(sub, qty)
    adj += m7Rule4(sub, qty)
    adj += m7Rule5(sub, qty)
    adj += m7Rule6(sub, qty)
    adj += m7Rule7(sub, qty)
    adj += m7Rule8(sub, qty)
    adj += m7Rule9(sub, qty)
    adj += m7Rule10(sub, qty)
    adj += m7Rule11(sub, qty)
    adj += m7Rule12(sub, qty)
    adj += m7Rule13(sub, qty)
    adj += m7Rule14(sub, qty)
    adj += m7Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M7Quote(7, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m7() {
    post("/m7/quote") {
        call.respond(calculate(call.receive<M7Request>()))
    }
}
