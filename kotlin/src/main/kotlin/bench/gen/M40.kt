package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M40Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M40Request(val customer: String, val items: List<M40Item>)

@Serializable
data class M40Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m40Rule1(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 8031) {
        return amount * 10 / 1000
    }
    if (amount % 3 == 0L) {
        return 91
    }
    return 2
}

private fun m40Rule2(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1936) {
        return amount * 20 / 1000
    }
    if (amount % 5 == 0L) {
        return 73
    }
    return 1
}

private fun m40Rule3(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 3252) {
        return amount * 12 / 1000
    }
    if (amount % 13 == 0L) {
        return 44
    }
    return 0
}

private fun m40Rule4(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2510) {
        return amount * 8 / 1000
    }
    if (amount % 7 == 0L) {
        return 66
    }
    return 8
}

private fun m40Rule5(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8511) {
        return amount * 2 / 1000
    }
    if (amount % 11 == 0L) {
        return 46
    }
    return 1
}

private fun m40Rule6(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 5863) {
        return amount * 26 / 1000
    }
    if (amount % 11 == 0L) {
        return 15
    }
    return 0
}

private fun m40Rule7(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4671) {
        return amount * 12 / 1000
    }
    if (amount % 5 == 0L) {
        return 89
    }
    return 7
}

private fun m40Rule8(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 7706) {
        return amount * 4 / 1000
    }
    if (amount % 2 == 0L) {
        return 63
    }
    return 1
}

private fun m40Rule9(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 4733) {
        return amount * 6 / 1000
    }
    if (amount % 4 == 0L) {
        return 71
    }
    return 4
}

private fun m40Rule10(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 2863) {
        return amount * 19 / 1000
    }
    if (amount % 6 == 0L) {
        return 69
    }
    return 4
}

private fun m40Rule11(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 726) {
        return amount * 1 / 1000
    }
    if (amount % 7 == 0L) {
        return 20
    }
    return 7
}

private fun m40Rule12(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8429) {
        return amount * 28 / 1000
    }
    if (amount % 2 == 0L) {
        return 5
    }
    return 1
}

private fun m40Rule13(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 6931) {
        return amount * 27 / 1000
    }
    if (amount % 9 == 0L) {
        return 21
    }
    return 7
}

private fun m40Rule14(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 4255) {
        return amount * 28 / 1000
    }
    if (amount % 11 == 0L) {
        return 67
    }
    return 1
}

private fun m40Rule15(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 5894) {
        return amount * 17 / 1000
    }
    if (amount % 5 == 0L) {
        return 40
    }
    return 2
}

private fun calculate(req: M40Request): M40Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m40Rule1(sub, qty)
    adj += m40Rule2(sub, qty)
    adj += m40Rule3(sub, qty)
    adj += m40Rule4(sub, qty)
    adj += m40Rule5(sub, qty)
    adj += m40Rule6(sub, qty)
    adj += m40Rule7(sub, qty)
    adj += m40Rule8(sub, qty)
    adj += m40Rule9(sub, qty)
    adj += m40Rule10(sub, qty)
    adj += m40Rule11(sub, qty)
    adj += m40Rule12(sub, qty)
    adj += m40Rule13(sub, qty)
    adj += m40Rule14(sub, qty)
    adj += m40Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M40Quote(40, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m40() {
    post("/m40/quote") {
        call.respond(calculate(call.receive<M40Request>()))
    }
}
