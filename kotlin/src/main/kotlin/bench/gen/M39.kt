package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M39Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M39Request(val customer: String, val items: List<M39Item>)

@Serializable
data class M39Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m39Rule1(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1834) {
        return amount * 26 / 1000
    }
    if (amount % 2 == 0L) {
        return 93
    }
    return 5
}

private fun m39Rule2(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7399) {
        return amount * 12 / 1000
    }
    if (amount % 9 == 0L) {
        return 85
    }
    return 2
}

private fun m39Rule3(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6126) {
        return amount * 17 / 1000
    }
    if (amount % 12 == 0L) {
        return 4
    }
    return 3
}

private fun m39Rule4(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 7829) {
        return amount * 23 / 1000
    }
    if (amount % 3 == 0L) {
        return 19
    }
    return 9
}

private fun m39Rule5(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7321) {
        return amount * 12 / 1000
    }
    if (amount % 10 == 0L) {
        return 31
    }
    return 9
}

private fun m39Rule6(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6993) {
        return amount * 9 / 1000
    }
    if (amount % 3 == 0L) {
        return 30
    }
    return 2
}

private fun m39Rule7(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2339) {
        return amount * 8 / 1000
    }
    if (amount % 6 == 0L) {
        return 84
    }
    return 1
}

private fun m39Rule8(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4621) {
        return amount * 23 / 1000
    }
    if (amount % 9 == 0L) {
        return 30
    }
    return 8
}

private fun m39Rule9(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4211) {
        return amount * 18 / 1000
    }
    if (amount % 11 == 0L) {
        return 90
    }
    return 1
}

private fun m39Rule10(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1814) {
        return amount * 28 / 1000
    }
    if (amount % 8 == 0L) {
        return 87
    }
    return 1
}

private fun m39Rule11(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2700) {
        return amount * 28 / 1000
    }
    if (amount % 10 == 0L) {
        return 71
    }
    return 8
}

private fun m39Rule12(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 8940) {
        return amount * 4 / 1000
    }
    if (amount % 9 == 0L) {
        return 88
    }
    return 6
}

private fun m39Rule13(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3305) {
        return amount * 7 / 1000
    }
    if (amount % 11 == 0L) {
        return 61
    }
    return 1
}

private fun m39Rule14(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 6617) {
        return amount * 25 / 1000
    }
    if (amount % 11 == 0L) {
        return 8
    }
    return 6
}

private fun m39Rule15(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1273) {
        return amount * 12 / 1000
    }
    if (amount % 2 == 0L) {
        return 2
    }
    return 9
}

private fun calculate(req: M39Request): M39Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m39Rule1(sub, qty)
    adj += m39Rule2(sub, qty)
    adj += m39Rule3(sub, qty)
    adj += m39Rule4(sub, qty)
    adj += m39Rule5(sub, qty)
    adj += m39Rule6(sub, qty)
    adj += m39Rule7(sub, qty)
    adj += m39Rule8(sub, qty)
    adj += m39Rule9(sub, qty)
    adj += m39Rule10(sub, qty)
    adj += m39Rule11(sub, qty)
    adj += m39Rule12(sub, qty)
    adj += m39Rule13(sub, qty)
    adj += m39Rule14(sub, qty)
    adj += m39Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M39Quote(39, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m39() {
    post("/m39/quote") {
        call.respond(calculate(call.receive<M39Request>()))
    }
}
