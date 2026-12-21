import Hummingbird

struct M47Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M47Request: Codable {
    let customer: String
    let items: [M47Item]
}

struct M47Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m47Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 4462 {
        return amount * 9 / 1000
    }
    if amount % 9 == 0 {
        return 12
    }
    return 8
}

private func m47Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1955 {
        return amount * 7 / 1000
    }
    if amount % 4 == 0 {
        return 55
    }
    return 4
}

private func m47Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 1219 {
        return amount * 23 / 1000
    }
    if amount % 9 == 0 {
        return 49
    }
    return 5
}

private func m47Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5337 {
        return amount * 14 / 1000
    }
    if amount % 8 == 0 {
        return 83
    }
    return 9
}

private func m47Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6272 {
        return amount * 8 / 1000
    }
    if amount % 8 == 0 {
        return 75
    }
    return 2
}

private func m47Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6600 {
        return amount * 3 / 1000
    }
    if amount % 12 == 0 {
        return 27
    }
    return 5
}

private func m47Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1809 {
        return amount * 25 / 1000
    }
    if amount % 9 == 0 {
        return 49
    }
    return 6
}

private func m47Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 7294 {
        return amount * 16 / 1000
    }
    if amount % 12 == 0 {
        return 97
    }
    return 0
}

private func m47Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 8078 {
        return amount * 30 / 1000
    }
    if amount % 9 == 0 {
        return 90
    }
    return 6
}

private func m47Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 8259 {
        return amount * 6 / 1000
    }
    if amount % 3 == 0 {
        return 57
    }
    return 6
}

private func m47Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2716 {
        return amount * 17 / 1000
    }
    if amount % 2 == 0 {
        return 86
    }
    return 3
}

private func m47Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7081 {
        return amount * 18 / 1000
    }
    if amount % 2 == 0 {
        return 88
    }
    return 4
}

private func m47Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5909 {
        return amount * 25 / 1000
    }
    if amount % 8 == 0 {
        return 99
    }
    return 7
}

private func m47Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1975 {
        return amount * 8 / 1000
    }
    if amount % 3 == 0 {
        return 74
    }
    return 0
}

private func m47Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 8641 {
        return amount * 3 / 1000
    }
    if amount % 5 == 0 {
        return 73
    }
    return 7
}

private func calculate(_ req: M47Request) -> M47Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m47Rule1(sub, qty)
    adj += m47Rule2(sub, qty)
    adj += m47Rule3(sub, qty)
    adj += m47Rule4(sub, qty)
    adj += m47Rule5(sub, qty)
    adj += m47Rule6(sub, qty)
    adj += m47Rule7(sub, qty)
    adj += m47Rule8(sub, qty)
    adj += m47Rule9(sub, qty)
    adj += m47Rule10(sub, qty)
    adj += m47Rule11(sub, qty)
    adj += m47Rule12(sub, qty)
    adj += m47Rule13(sub, qty)
    adj += m47Rule14(sub, qty)
    adj += m47Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M47Quote(
        module: 47, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM47(_ router: Router<BasicRequestContext>) {
    router.post("m47/quote") { request, context -> M47Quote in
        calculate(try await request.decode(as: M47Request.self, context: context))
    }
}
