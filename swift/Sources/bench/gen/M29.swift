import Hummingbird

struct M29Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M29Request: Codable {
    let customer: String
    let items: [M29Item]
}

struct M29Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m29Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5546 {
        return amount * 7 / 1000
    }
    if amount % 2 == 0 {
        return 9
    }
    return 8
}

private func m29Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1407 {
        return amount * 17 / 1000
    }
    if amount % 7 == 0 {
        return 43
    }
    return 4
}

private func m29Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1979 {
        return amount * 1 / 1000
    }
    if amount % 8 == 0 {
        return 98
    }
    return 7
}

private func m29Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4862 {
        return amount * 8 / 1000
    }
    if amount % 4 == 0 {
        return 73
    }
    return 5
}

private func m29Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3178 {
        return amount * 23 / 1000
    }
    if amount % 7 == 0 {
        return 74
    }
    return 9
}

private func m29Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6335 {
        return amount * 17 / 1000
    }
    if amount % 9 == 0 {
        return 67
    }
    return 1
}

private func m29Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6344 {
        return amount * 23 / 1000
    }
    if amount % 5 == 0 {
        return 42
    }
    return 6
}

private func m29Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5276 {
        return amount * 28 / 1000
    }
    if amount % 3 == 0 {
        return 94
    }
    return 7
}

private func m29Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8910 {
        return amount * 1 / 1000
    }
    if amount % 10 == 0 {
        return 69
    }
    return 2
}

private func m29Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4490 {
        return amount * 3 / 1000
    }
    if amount % 5 == 0 {
        return 80
    }
    return 2
}

private func m29Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2182 {
        return amount * 10 / 1000
    }
    if amount % 6 == 0 {
        return 72
    }
    return 0
}

private func m29Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2080 {
        return amount * 30 / 1000
    }
    if amount % 13 == 0 {
        return 95
    }
    return 3
}

private func m29Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 789 {
        return amount * 27 / 1000
    }
    if amount % 11 == 0 {
        return 82
    }
    return 9
}

private func m29Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4405 {
        return amount * 23 / 1000
    }
    if amount % 9 == 0 {
        return 14
    }
    return 5
}

private func m29Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3432 {
        return amount * 2 / 1000
    }
    if amount % 6 == 0 {
        return 16
    }
    return 7
}

private func calculate(_ req: M29Request) -> M29Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m29Rule1(sub, qty)
    adj += m29Rule2(sub, qty)
    adj += m29Rule3(sub, qty)
    adj += m29Rule4(sub, qty)
    adj += m29Rule5(sub, qty)
    adj += m29Rule6(sub, qty)
    adj += m29Rule7(sub, qty)
    adj += m29Rule8(sub, qty)
    adj += m29Rule9(sub, qty)
    adj += m29Rule10(sub, qty)
    adj += m29Rule11(sub, qty)
    adj += m29Rule12(sub, qty)
    adj += m29Rule13(sub, qty)
    adj += m29Rule14(sub, qty)
    adj += m29Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M29Quote(
        module: 29, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM29(_ router: Router<BasicRequestContext>) {
    router.post("m29/quote") { request, context -> M29Quote in
        calculate(try await request.decode(as: M29Request.self, context: context))
    }
}
