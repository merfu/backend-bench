package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M4Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M4Request(val customer: String, val items: List<M4Item>)

@Serializable
data class M4Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m4Rule1(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 4112) {
        return amount * 4 / 1000
    }
    if (amount % 5 == 0L) {
        return 61
    }
    return 3
}

private fun m4Rule2(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 3848) {
        return amount * 16 / 1000
    }
    if (amount % 11 == 0L) {
        return 79
    }
    return 0
}

private fun m4Rule3(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 6136) {
        return amount * 26 / 1000
    }
    if (amount % 12 == 0L) {
        return 11
    }
    return 1
}

private fun m4Rule4(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 3765) {
        return amount * 16 / 1000
    }
    if (amount % 4 == 0L) {
        return 56
    }
    return 5
}

private fun m4Rule5(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6985) {
        return amount * 15 / 1000
    }
    if (amount % 8 == 0L) {
        return 96
    }
    return 1
}

private fun m4Rule6(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 3285) {
        return amount * 5 / 1000
    }
    if (amount % 2 == 0L) {
        return 20
    }
    return 9
}

private fun m4Rule7(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2894) {
        return amount * 20 / 1000
    }
    if (amount % 11 == 0L) {
        return 61
    }
    return 5
}

private fun m4Rule8(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 2646) {
        return amount * 1 / 1000
    }
    if (amount % 2 == 0L) {
        return 93
    }
    return 1
}

private fun m4Rule9(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2781) {
        return amount * 14 / 1000
    }
    if (amount % 5 == 0L) {
        return 28
    }
    return 0
}

private fun m4Rule10(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 3986) {
        return amount * 10 / 1000
    }
    if (amount % 10 == 0L) {
        return 31
    }
    return 9
}

private fun m4Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 4749) {
        return amount * 18 / 1000
    }
    if (amount % 8 == 0L) {
        return 17
    }
    return 0
}

private fun m4Rule12(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8006) {
        return amount * 22 / 1000
    }
    if (amount % 11 == 0L) {
        return 67
    }
    return 6
}

private fun m4Rule13(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2642) {
        return amount * 18 / 1000
    }
    if (amount % 4 == 0L) {
        return 68
    }
    return 8
}

private fun m4Rule14(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7711) {
        return amount * 25 / 1000
    }
    if (amount % 4 == 0L) {
        return 78
    }
    return 0
}

private fun m4Rule15(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 3323) {
        return amount * 5 / 1000
    }
    if (amount % 9 == 0L) {
        return 80
    }
    return 1
}

private fun calculate(req: M4Request): M4Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m4Rule1(sub, qty)
    adj += m4Rule2(sub, qty)
    adj += m4Rule3(sub, qty)
    adj += m4Rule4(sub, qty)
    adj += m4Rule5(sub, qty)
    adj += m4Rule6(sub, qty)
    adj += m4Rule7(sub, qty)
    adj += m4Rule8(sub, qty)
    adj += m4Rule9(sub, qty)
    adj += m4Rule10(sub, qty)
    adj += m4Rule11(sub, qty)
    adj += m4Rule12(sub, qty)
    adj += m4Rule13(sub, qty)
    adj += m4Rule14(sub, qty)
    adj += m4Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M4Quote(4, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m4() {
    post("/m4/quote") {
        call.respond(calculate(call.receive<M4Request>()))
    }
}
