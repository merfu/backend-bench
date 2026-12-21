package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M27Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M27Request(val customer: String, val items: List<M27Item>)

@Serializable
data class M27Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m27Rule1(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 6696) {
        return amount * 3 / 1000
    }
    if (amount % 2 == 0L) {
        return 7
    }
    return 0
}

private fun m27Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6556) {
        return amount * 28 / 1000
    }
    if (amount % 13 == 0L) {
        return 59
    }
    return 7
}

private fun m27Rule3(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 7010) {
        return amount * 30 / 1000
    }
    if (amount % 3 == 0L) {
        return 91
    }
    return 1
}

private fun m27Rule4(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 5721) {
        return amount * 19 / 1000
    }
    if (amount % 5 == 0L) {
        return 83
    }
    return 1
}

private fun m27Rule5(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 6940) {
        return amount * 6 / 1000
    }
    if (amount % 9 == 0L) {
        return 21
    }
    return 5
}

private fun m27Rule6(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4132) {
        return amount * 6 / 1000
    }
    if (amount % 2 == 0L) {
        return 33
    }
    return 5
}

private fun m27Rule7(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 955) {
        return amount * 27 / 1000
    }
    if (amount % 2 == 0L) {
        return 34
    }
    return 8
}

private fun m27Rule8(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 1413) {
        return amount * 4 / 1000
    }
    if (amount % 4 == 0L) {
        return 41
    }
    return 0
}

private fun m27Rule9(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5395) {
        return amount * 19 / 1000
    }
    if (amount % 11 == 0L) {
        return 57
    }
    return 1
}

private fun m27Rule10(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5807) {
        return amount * 12 / 1000
    }
    if (amount % 6 == 0L) {
        return 50
    }
    return 1
}

private fun m27Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8385) {
        return amount * 13 / 1000
    }
    if (amount % 4 == 0L) {
        return 57
    }
    return 3
}

private fun m27Rule12(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 706) {
        return amount * 15 / 1000
    }
    if (amount % 13 == 0L) {
        return 25
    }
    return 0
}

private fun m27Rule13(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4113) {
        return amount * 3 / 1000
    }
    if (amount % 11 == 0L) {
        return 48
    }
    return 2
}

private fun m27Rule14(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2089) {
        return amount * 30 / 1000
    }
    if (amount % 8 == 0L) {
        return 3
    }
    return 1
}

private fun m27Rule15(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6066) {
        return amount * 11 / 1000
    }
    if (amount % 5 == 0L) {
        return 62
    }
    return 1
}

private fun calculate(req: M27Request): M27Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m27Rule1(sub, qty)
    adj += m27Rule2(sub, qty)
    adj += m27Rule3(sub, qty)
    adj += m27Rule4(sub, qty)
    adj += m27Rule5(sub, qty)
    adj += m27Rule6(sub, qty)
    adj += m27Rule7(sub, qty)
    adj += m27Rule8(sub, qty)
    adj += m27Rule9(sub, qty)
    adj += m27Rule10(sub, qty)
    adj += m27Rule11(sub, qty)
    adj += m27Rule12(sub, qty)
    adj += m27Rule13(sub, qty)
    adj += m27Rule14(sub, qty)
    adj += m27Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M27Quote(27, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m27() {
    post("/m27/quote") {
        call.respond(calculate(call.receive<M27Request>()))
    }
}
