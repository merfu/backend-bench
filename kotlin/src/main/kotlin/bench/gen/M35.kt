package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M35Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M35Request(val customer: String, val items: List<M35Item>)

@Serializable
data class M35Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m35Rule1(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4918) {
        return amount * 18 / 1000
    }
    if (amount % 4 == 0L) {
        return 72
    }
    return 7
}

private fun m35Rule2(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 4435) {
        return amount * 6 / 1000
    }
    if (amount % 7 == 0L) {
        return 46
    }
    return 3
}

private fun m35Rule3(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 6675) {
        return amount * 21 / 1000
    }
    if (amount % 11 == 0L) {
        return 27
    }
    return 4
}

private fun m35Rule4(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8771) {
        return amount * 7 / 1000
    }
    if (amount % 5 == 0L) {
        return 58
    }
    return 2
}

private fun m35Rule5(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 7714) {
        return amount * 19 / 1000
    }
    if (amount % 7 == 0L) {
        return 69
    }
    return 3
}

private fun m35Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 8859) {
        return amount * 7 / 1000
    }
    if (amount % 4 == 0L) {
        return 97
    }
    return 1
}

private fun m35Rule7(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 1998) {
        return amount * 18 / 1000
    }
    if (amount % 6 == 0L) {
        return 95
    }
    return 6
}

private fun m35Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 2876) {
        return amount * 10 / 1000
    }
    if (amount % 2 == 0L) {
        return 50
    }
    return 1
}

private fun m35Rule9(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 4293) {
        return amount * 11 / 1000
    }
    if (amount % 5 == 0L) {
        return 85
    }
    return 1
}

private fun m35Rule10(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 6422) {
        return amount * 26 / 1000
    }
    if (amount % 10 == 0L) {
        return 98
    }
    return 4
}

private fun m35Rule11(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1579) {
        return amount * 23 / 1000
    }
    if (amount % 6 == 0L) {
        return 12
    }
    return 3
}

private fun m35Rule12(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2566) {
        return amount * 27 / 1000
    }
    if (amount % 13 == 0L) {
        return 52
    }
    return 4
}

private fun m35Rule13(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7108) {
        return amount * 28 / 1000
    }
    if (amount % 9 == 0L) {
        return 81
    }
    return 2
}

private fun m35Rule14(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 3390) {
        return amount * 1 / 1000
    }
    if (amount % 7 == 0L) {
        return 87
    }
    return 5
}

private fun m35Rule15(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 913) {
        return amount * 22 / 1000
    }
    if (amount % 13 == 0L) {
        return 90
    }
    return 7
}

private fun calculate(req: M35Request): M35Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m35Rule1(sub, qty)
    adj += m35Rule2(sub, qty)
    adj += m35Rule3(sub, qty)
    adj += m35Rule4(sub, qty)
    adj += m35Rule5(sub, qty)
    adj += m35Rule6(sub, qty)
    adj += m35Rule7(sub, qty)
    adj += m35Rule8(sub, qty)
    adj += m35Rule9(sub, qty)
    adj += m35Rule10(sub, qty)
    adj += m35Rule11(sub, qty)
    adj += m35Rule12(sub, qty)
    adj += m35Rule13(sub, qty)
    adj += m35Rule14(sub, qty)
    adj += m35Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M35Quote(35, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m35() {
    post("/m35/quote") {
        call.respond(calculate(call.receive<M35Request>()))
    }
}
