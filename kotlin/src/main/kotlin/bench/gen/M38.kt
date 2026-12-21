package bench.gen

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class M38Item(val sku: String, val qty: Long, @SerialName("price_cents") val priceCents: Long)

@Serializable
data class M38Request(val customer: String, val items: List<M38Item>)

@Serializable
data class M38Quote(
    val module: Int,
    val customer: String,
    val items: Int,
    @SerialName("subtotal_cents") val subtotalCents: Long,
    @SerialName("discount_cents") val discountCents: Long,
    @SerialName("tax_cents") val taxCents: Long,
    @SerialName("total_cents") val totalCents: Long,
)

private fun m38Rule1(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 6976) {
        return amount * 27 / 1000
    }
    if (amount % 4 == 0L) {
        return 38
    }
    return 5
}

private fun m38Rule2(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 3260) {
        return amount * 4 / 1000
    }
    if (amount % 13 == 0L) {
        return 40
    }
    return 9
}

private fun m38Rule3(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 6715) {
        return amount * 6 / 1000
    }
    if (amount % 12 == 0L) {
        return 46
    }
    return 5
}

private fun m38Rule4(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 6537) {
        return amount * 5 / 1000
    }
    if (amount % 10 == 0L) {
        return 48
    }
    return 4
}

private fun m38Rule5(amount: Long, qty: Long): Long {
    if (qty >= 4 && amount > 1445) {
        return amount * 2 / 1000
    }
    if (amount % 3 == 0L) {
        return 73
    }
    return 6
}

private fun m38Rule6(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 4046) {
        return amount * 16 / 1000
    }
    if (amount % 8 == 0L) {
        return 64
    }
    return 2
}

private fun m38Rule7(amount: Long, qty: Long): Long {
    if (qty >= 5 && amount > 1814) {
        return amount * 5 / 1000
    }
    if (amount % 13 == 0L) {
        return 30
    }
    return 2
}

private fun m38Rule8(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 7761) {
        return amount * 21 / 1000
    }
    if (amount % 8 == 0L) {
        return 12
    }
    return 0
}

private fun m38Rule9(amount: Long, qty: Long): Long {
    if (qty >= 8 && amount > 8354) {
        return amount * 7 / 1000
    }
    if (amount % 5 == 0L) {
        return 93
    }
    return 5
}

private fun m38Rule10(amount: Long, qty: Long): Long {
    if (qty >= 1 && amount > 1024) {
        return amount * 27 / 1000
    }
    if (amount % 11 == 0L) {
        return 66
    }
    return 6
}

private fun m38Rule11(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 5140) {
        return amount * 3 / 1000
    }
    if (amount % 12 == 0L) {
        return 8
    }
    return 8
}

private fun m38Rule12(amount: Long, qty: Long): Long {
    if (qty >= 7 && amount > 6048) {
        return amount * 3 / 1000
    }
    if (amount % 9 == 0L) {
        return 2
    }
    return 2
}

private fun m38Rule13(amount: Long, qty: Long): Long {
    if (qty >= 3 && amount > 6706) {
        return amount * 10 / 1000
    }
    if (amount % 2 == 0L) {
        return 57
    }
    return 9
}

private fun m38Rule14(amount: Long, qty: Long): Long {
    if (qty >= 6 && amount > 3701) {
        return amount * 16 / 1000
    }
    if (amount % 3 == 0L) {
        return 70
    }
    return 5
}

private fun m38Rule15(amount: Long, qty: Long): Long {
    if (qty >= 9 && amount > 8044) {
        return amount * 14 / 1000
    }
    if (amount % 10 == 0L) {
        return 81
    }
    return 2
}

private fun calculate(req: M38Request): M38Quote {
    val sub = req.items.sumOf { it.qty * it.priceCents }
    val qty = req.items.sumOf { it.qty }
    var adj = 0L
    adj += m38Rule1(sub, qty)
    adj += m38Rule2(sub, qty)
    adj += m38Rule3(sub, qty)
    adj += m38Rule4(sub, qty)
    adj += m38Rule5(sub, qty)
    adj += m38Rule6(sub, qty)
    adj += m38Rule7(sub, qty)
    adj += m38Rule8(sub, qty)
    adj += m38Rule9(sub, qty)
    adj += m38Rule10(sub, qty)
    adj += m38Rule11(sub, qty)
    adj += m38Rule12(sub, qty)
    adj += m38Rule13(sub, qty)
    adj += m38Rule14(sub, qty)
    adj += m38Rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    return M38Quote(38, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)
}

fun Route.m38() {
    post("/m38/quote") {
        call.respond(calculate(call.receive<M38Request>()))
    }
}
