package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M19Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M19Request(val customer: String, val items: List<M19Item>)

@Serializable
data class M19Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m19Rule1(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 3870) {
        return amount * 7 / 1000
    }
    if (amount % 3 == 0L) {
        return 5
    }
    return 0
}

private fun m19Rule2(amount: Long, qty: Long): Long {
    if (qty >= 2 && amount > 5208) {
        return amount * 16 / 1000
    }
    if (amount % 3 == 0L) {
        return 17
    }
    return 1
}

private fun m19Rule3(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 5324) {
        return amount * 11 / 1000
    }
    if (amount % 7 == 0L) {
        return 55
    }
    return 4
}

private fun m19Rule4(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6249) {
        return amount * 9 / 1000
    }
    if (amount % 6 == 0L) {
        return 7
    }
    return 5
}

private fun m19Rule5(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8753) {
        return amount * 16 / 1000
    }
    if (amount % 6 == 0L) {
        return 80
    }
    return 0
}

private fun m19Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 1011) {
        return amount * 14 / 1000
    }
    if (amount % 10 == 0L) {
        return 99
    }
    return 1
}

private fun m19Rule7(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8183) {
        return amount * 23 / 1000
    }
    if (amount % 2 == 0L) {
        return 69
    }
    return 9
}

private fun m19Rule8(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1989) {
        return amount * 19 / 1000
    }
    if (amount % 6 == 0L) {
        return 22
    }
    return 6
}

private fun m19Rule9(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 3810) {
        return amount * 10 / 1000
    }
    if (amount % 2 == 0L) {
        return 1
    }
    return 5
}

private fun m19Rule10(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2067) {
        return amount * 16 / 1000
    }
    if (amount % 13 == 0L) {
        return 24
    }
    return 7
}

private fun m19Rule11(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 8940) {
        return amount * 9 / 1000
    }
    if (amount % 11 == 0L) {
        return 21
    }
    return 4
}

private fun m19Rule12(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 4293) {
        return amount * 16 / 1000
    }
    if (amount % 4 == 0L) {
        return 15
    }
    return 1
}

private fun m19Rule13(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 2213) {
        return amount * 21 / 1000
    }
    if (amount % 7 == 0L) {
        return 46
    }
    return 1
}

private fun m19Rule14(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 6965) {
        return amount * 29 / 1000
    }
    if (amount % 13 == 0L) {
        return 12
    }
    return 6
}

private fun m19Rule15(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6594) {
        return amount * 7 / 1000
    }
    if (amount % 6 == 0L) {
        return 34
    }
    return 6
}

private fun calculate(req: M19Request): M19Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m19Rule1(sub, qty)
    adj += m19Rule2(sub, qty)
    adj += m19Rule3(sub, qty)
    adj += m19Rule4(sub, qty)
    adj += m19Rule5(sub, qty)
    adj += m19Rule6(sub, qty)
    adj += m19Rule7(sub, qty)
    adj += m19Rule8(sub, qty)
    adj += m19Rule9(sub, qty)
    adj += m19Rule10(sub, qty)
    adj += m19Rule11(sub, qty)
    adj += m19Rule12(sub, qty)
    adj += m19Rule13(sub, qty)
    adj += m19Rule14(sub, qty)
    adj += m19Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M19Quote(19, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m19() {
    post("/m19/quote") {
        call.respond(calculate(call.receive<M19Request>()))
    }
}
