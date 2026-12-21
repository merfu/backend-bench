import Hummingbird

struct M36Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M36Request: Codable {
    let customer: String
    let items: [M36Item]
}

struct M36Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m36Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7062 {
        return amount * 12 / 1000
    }
    if amount % 12 == 0 {
        return 13
    }
    return 2
}

private func m36Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2387 {
        return amount * 9 / 1000
    }
    if amount % 11 == 0 {
        return 94
    }
    return 3
}

private func m36Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7129 {
        return amount * 2 / 1000
    }
    if amount % 11 == 0 {
        return 21
    }
    return 6
}

private func m36Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5465 {
        return amount * 5 / 1000
    }
    if amount % 8 == 0 {
        return 95
    }
    return 0
}

private func m36Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5594 {
        return amount * 21 / 1000
    }
    if amount % 12 == 0 {
        return 23
    }
    return 9
}

private func m36Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 8657 {
        return amount * 23 / 1000
    }
    if amount % 10 == 0 {
        return 33
    }
    return 6
}

private func m36Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 515 {
        return amount * 4 / 1000
    }
    if amount % 12 == 0 {
        return 37
    }
    return 0
}

private func m36Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4505 {
        return amount * 22 / 1000
    }
    if amount % 3 == 0 {
        return 5
    }
    return 5
}

private func m36Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6163 {
        return amount * 24 / 1000
    }
    if amount % 3 == 0 {
        return 54
    }
    return 6
}

private func m36Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5106 {
        return amount * 17 / 1000
    }
    if amount % 3 == 0 {
        return 45
    }
    return 6
}

private func m36Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6075 {
        return amount * 23 / 1000
    }
    if amount % 10 == 0 {
        return 95
    }
    return 7
}

private func m36Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1389 {
        return amount * 22 / 1000
    }
    if amount % 13 == 0 {
        return 27
    }
    return 6
}

private func m36Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2591 {
        return amount * 16 / 1000
    }
    if amount % 5 == 0 {
        return 6
    }
    return 8
}

private func m36Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 3359 {
        return amount * 18 / 1000
    }
    if amount % 4 == 0 {
        return 82
    }
    return 3
}

private func m36Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 4764 {
        return amount * 8 / 1000
    }
    if amount % 2 == 0 {
        return 22
    }
    return 5
}

private func calculate(_ req: M36Request) -> M36Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m36Rule1(sub, qty)
    adj += m36Rule2(sub, qty)
    adj += m36Rule3(sub, qty)
    adj += m36Rule4(sub, qty)
    adj += m36Rule5(sub, qty)
    adj += m36Rule6(sub, qty)
    adj += m36Rule7(sub, qty)
    adj += m36Rule8(sub, qty)
    adj += m36Rule9(sub, qty)
    adj += m36Rule10(sub, qty)
    adj += m36Rule11(sub, qty)
    adj += m36Rule12(sub, qty)
    adj += m36Rule13(sub, qty)
    adj += m36Rule14(sub, qty)
    adj += m36Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M36Quote(
        module: 36, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM36(_ router: Router<BasicRequestContext>) {
    router.post("m36/quote") { request, context -> M36Quote in
        calculate(try await request.decode(as: M36Request.self, context: context))
    }
}
