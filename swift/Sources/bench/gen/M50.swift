import Hummingbird

struct M50Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M50Request: Codable {
    let customer: String
    let items: [M50Item]
}

struct M50Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m50Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2023 {
        return amount * 7 / 1000
    }
    if amount % 9 == 0 {
        return 36
    }
    return 4
}

private func m50Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1948 {
        return amount * 7 / 1000
    }
    if amount % 4 == 0 {
        return 61
    }
    return 4
}

private func m50Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5412 {
        return amount * 2 / 1000
    }
    if amount % 11 == 0 {
        return 77
    }
    return 1
}

private func m50Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6140 {
        return amount * 7 / 1000
    }
    if amount % 4 == 0 {
        return 85
    }
    return 4
}

private func m50Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3317 {
        return amount * 11 / 1000
    }
    if amount % 7 == 0 {
        return 58
    }
    return 7
}

private func m50Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5899 {
        return amount * 24 / 1000
    }
    if amount % 7 == 0 {
        return 23
    }
    return 1
}

private func m50Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1637 {
        return amount * 24 / 1000
    }
    if amount % 10 == 0 {
        return 59
    }
    return 1
}

private func m50Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2350 {
        return amount * 26 / 1000
    }
    if amount % 4 == 0 {
        return 77
    }
    return 6
}

private func m50Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1088 {
        return amount * 2 / 1000
    }
    if amount % 2 == 0 {
        return 66
    }
    return 9
}

private func m50Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 7266 {
        return amount * 21 / 1000
    }
    if amount % 13 == 0 {
        return 17
    }
    return 6
}

private func m50Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 1749 {
        return amount * 12 / 1000
    }
    if amount % 13 == 0 {
        return 85
    }
    return 2
}

private func m50Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 3280 {
        return amount * 22 / 1000
    }
    if amount % 3 == 0 {
        return 43
    }
    return 0
}

private func m50Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5470 {
        return amount * 5 / 1000
    }
    if amount % 6 == 0 {
        return 13
    }
    return 1
}

private func m50Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2418 {
        return amount * 5 / 1000
    }
    if amount % 9 == 0 {
        return 35
    }
    return 8
}

private func m50Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2426 {
        return amount * 11 / 1000
    }
    if amount % 9 == 0 {
        return 32
    }
    return 2
}

private func calculate(_ req: M50Request) -> M50Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m50Rule1(sub, qty)
    adj += m50Rule2(sub, qty)
    adj += m50Rule3(sub, qty)
    adj += m50Rule4(sub, qty)
    adj += m50Rule5(sub, qty)
    adj += m50Rule6(sub, qty)
    adj += m50Rule7(sub, qty)
    adj += m50Rule8(sub, qty)
    adj += m50Rule9(sub, qty)
    adj += m50Rule10(sub, qty)
    adj += m50Rule11(sub, qty)
    adj += m50Rule12(sub, qty)
    adj += m50Rule13(sub, qty)
    adj += m50Rule14(sub, qty)
    adj += m50Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M50Quote(
        module: 50, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM50(_ router: Router<BasicRequestContext>) {
    router.post("m50/quote") { request, context -> M50Quote in
        calculate(try await request.decode(as: M50Request.self, context: context))
    }
}
