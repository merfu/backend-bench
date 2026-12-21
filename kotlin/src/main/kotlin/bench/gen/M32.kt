package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M32Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M32Request(val customer: String, val items: List<M32Item>)

@Serializable
data class M32Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m32Rule1(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 2585) {
        return amount * 14 / 1000
    }
    if (amount % 3 == 0L) {
        return 1
    }
    return 6
}

private fun m32Rule2(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 2424) {
        return amount * 16 / 1000
    }
    if (amount % 8 == 0L) {
        return 74
    }
    return 2
}

private fun m32Rule3(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 5076) {
        return amount * 28 / 1000
    }
    if (amount % 11 == 0L) {
        return 78
    }
    return 1
}

private fun m32Rule4(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 7910) {
        return amount * 23 / 1000
    }
    if (amount % 9 == 0L) {
        return 37
    }
    return 5
}

private fun m32Rule5(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 6282) {
        return amount * 13 / 1000
    }
    if (amount % 10 == 0L) {
        return 72
    }
    return 9
}

private fun m32Rule6(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 5775) {
        return amount * 1 / 1000
    }
    if (amount % 13 == 0L) {
        return 64
    }
    return 6
}

private fun m32Rule7(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 5415) {
        return amount * 6 / 1000
    }
    if (amount % 10 == 0L) {
        return 39
    }
    return 2
}

private fun m32Rule8(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 6676) {
        return amount * 19 / 1000
    }
    if (amount % 5 == 0L) {
        return 12
    }
    return 5
}

private fun m32Rule9(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 4475) {
        return amount * 11 / 1000
    }
    if (amount % 5 == 0L) {
        return 55
    }
    return 0
}

private fun m32Rule10(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1277) {
        return amount * 9 / 1000
    }
    if (amount % 11 == 0L) {
        return 64
    }
    return 4
}

private fun m32Rule11(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 5618) {
        return amount * 18 / 1000
    }
    if (amount % 11 == 0L) {
        return 56
    }
    return 8
}

private fun m32Rule12(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 7546) {
        return amount * 13 / 1000
    }
    if (amount % 9 == 0L) {
        return 46
    }
    return 0
}

private fun m32Rule13(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 7923) {
        return amount * 1 / 1000
    }
    if (amount % 12 == 0L) {
        return 9
    }
    return 8
}

private fun m32Rule14(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 2121) {
        return amount * 14 / 1000
    }
    if (amount % 7 == 0L) {
        return 65
    }
    return 6
}

private fun m32Rule15(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 3026) {
        return amount * 29 / 1000
    }
    if (amount % 5 == 0L) {
        return 54
    }
    return 7
}

private fun calculate(req: M32Request): M32Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m32Rule1(sub, qty)
    adj += m32Rule2(sub, qty)
    adj += m32Rule3(sub, qty)
    adj += m32Rule4(sub, qty)
    adj += m32Rule5(sub, qty)
    adj += m32Rule6(sub, qty)
    adj += m32Rule7(sub, qty)
    adj += m32Rule8(sub, qty)
    adj += m32Rule9(sub, qty)
    adj += m32Rule10(sub, qty)
    adj += m32Rule11(sub, qty)
    adj += m32Rule12(sub, qty)
    adj += m32Rule13(sub, qty)
    adj += m32Rule14(sub, qty)
    adj += m32Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M32Quote(32, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m32() {
    post("/m32/quote") {
        call.respond(calculate(call.receive<M32Request>()))
    }
}
