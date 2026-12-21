import Hummingbird

struct M31Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M31Request: Codable {
    let customer: String
    let items: [M31Item]
}

struct M31Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m31Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 8917 {
        return amount * 29 / 1000
    }
    if amount % 6 == 0 {
        return 11
    }
    return 7
}

private func m31Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2931 {
        return amount * 15 / 1000
    }
    if amount % 3 == 0 {
        return 66
    }
    return 2
}

private func m31Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7160 {
        return amount * 19 / 1000
    }
    if amount % 6 == 0 {
        return 36
    }
    return 3
}

private func m31Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5204 {
        return amount * 27 / 1000
    }
    if amount % 9 == 0 {
        return 79
    }
    return 9
}

private func m31Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6834 {
        return amount * 7 / 1000
    }
    if amount % 10 == 0 {
        return 91
    }
    return 5
}

private func m31Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5475 {
        return amount * 20 / 1000
    }
    if amount % 9 == 0 {
        return 61
    }
    return 4
}

private func m31Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4469 {
        return amount * 11 / 1000
    }
    if amount % 5 == 0 {
        return 25
    }
    return 8
}

private func m31Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6777 {
        return amount * 19 / 1000
    }
    if amount % 8 == 0 {
        return 2
    }
    return 5
}

private func m31Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4408 {
        return amount * 11 / 1000
    }
    if amount % 10 == 0 {
        return 42
    }
    return 7
}

private func m31Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5166 {
        return amount * 29 / 1000
    }
    if amount % 5 == 0 {
        return 38
    }
    return 0
}

private func m31Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3097 {
        return amount * 18 / 1000
    }
    if amount % 3 == 0 {
        return 78
    }
    return 5
}

private func m31Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1516 {
        return amount * 17 / 1000
    }
    if amount % 8 == 0 {
        return 57
    }
    return 5
}

private func m31Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 4189 {
        return amount * 22 / 1000
    }
    if amount % 13 == 0 {
        return 20
    }
    return 6
}

private func m31Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 6274 {
        return amount * 5 / 1000
    }
    if amount % 12 == 0 {
        return 26
    }
    return 9
}

private func m31Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 8983 {
        return amount * 4 / 1000
    }
    if amount % 13 == 0 {
        return 96
    }
    return 7
}

private func calculate(_ req: M31Request) -> M31Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m31Rule1(sub, qty)
    adj += m31Rule2(sub, qty)
    adj += m31Rule3(sub, qty)
    adj += m31Rule4(sub, qty)
    adj += m31Rule5(sub, qty)
    adj += m31Rule6(sub, qty)
    adj += m31Rule7(sub, qty)
    adj += m31Rule8(sub, qty)
    adj += m31Rule9(sub, qty)
    adj += m31Rule10(sub, qty)
    adj += m31Rule11(sub, qty)
    adj += m31Rule12(sub, qty)
    adj += m31Rule13(sub, qty)
    adj += m31Rule14(sub, qty)
    adj += m31Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M31Quote(
        module: 31, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM31(_ router: Router<BasicRequestContext>) {
    router.post("m31/quote") { request, context -> M31Quote in
        calculate(try await request.decode(as: M31Request.self, context: context))
    }
}
