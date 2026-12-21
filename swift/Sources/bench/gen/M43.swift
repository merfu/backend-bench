import Hummingbird

struct M43Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M43Request: Codable {
    let customer: String
    let items: [M43Item]
}

struct M43Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m43Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1972 {
        return amount * 12 / 1000
    }
    if amount % 7 == 0 {
        return 55
    }
    return 5
}

private func m43Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3013 {
        return amount * 22 / 1000
    }
    if amount % 11 == 0 {
        return 74
    }
    return 5
}

private func m43Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4724 {
        return amount * 27 / 1000
    }
    if amount % 13 == 0 {
        return 62
    }
    return 0
}

private func m43Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7924 {
        return amount * 18 / 1000
    }
    if amount % 6 == 0 {
        return 47
    }
    return 8
}

private func m43Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 4988 {
        return amount * 5 / 1000
    }
    if amount % 6 == 0 {
        return 2
    }
    return 8
}

private func m43Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2134 {
        return amount * 21 / 1000
    }
    if amount % 7 == 0 {
        return 20
    }
    return 3
}

private func m43Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1973 {
        return amount * 30 / 1000
    }
    if amount % 2 == 0 {
        return 80
    }
    return 2
}

private func m43Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1485 {
        return amount * 18 / 1000
    }
    if amount % 10 == 0 {
        return 27
    }
    return 8
}

private func m43Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4745 {
        return amount * 20 / 1000
    }
    if amount % 7 == 0 {
        return 95
    }
    return 2
}

private func m43Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 3155 {
        return amount * 17 / 1000
    }
    if amount % 2 == 0 {
        return 45
    }
    return 3
}

private func m43Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8674 {
        return amount * 7 / 1000
    }
    if amount % 12 == 0 {
        return 45
    }
    return 6
}

private func m43Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 3974 {
        return amount * 11 / 1000
    }
    if amount % 2 == 0 {
        return 14
    }
    return 0
}

private func m43Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 7083 {
        return amount * 22 / 1000
    }
    if amount % 7 == 0 {
        return 8
    }
    return 3
}

private func m43Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 7216 {
        return amount * 30 / 1000
    }
    if amount % 8 == 0 {
        return 85
    }
    return 3
}

private func m43Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4627 {
        return amount * 1 / 1000
    }
    if amount % 6 == 0 {
        return 91
    }
    return 6
}

private func calculate(_ req: M43Request) -> M43Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m43Rule1(sub, qty)
    adj += m43Rule2(sub, qty)
    adj += m43Rule3(sub, qty)
    adj += m43Rule4(sub, qty)
    adj += m43Rule5(sub, qty)
    adj += m43Rule6(sub, qty)
    adj += m43Rule7(sub, qty)
    adj += m43Rule8(sub, qty)
    adj += m43Rule9(sub, qty)
    adj += m43Rule10(sub, qty)
    adj += m43Rule11(sub, qty)
    adj += m43Rule12(sub, qty)
    adj += m43Rule13(sub, qty)
    adj += m43Rule14(sub, qty)
    adj += m43Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M43Quote(
        module: 43, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM43(_ router: Router<BasicRequestContext>) {
    router.post("m43/quote") { request, context -> M43Quote in
        calculate(try await request.decode(as: M43Request.self, context: context))
    }
}
