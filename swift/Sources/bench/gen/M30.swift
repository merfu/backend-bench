import Hummingbird

struct M30Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M30Request: Codable {
    let customer: String
    let items: [M30Item]
}

struct M30Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m30Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8704 {
        return amount * 25 / 1000
    }
    if amount % 6 == 0 {
        return 15
    }
    return 1
}

private func m30Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 7146 {
        return amount * 29 / 1000
    }
    if amount % 4 == 0 {
        return 70
    }
    return 9
}

private func m30Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4219 {
        return amount * 5 / 1000
    }
    if amount % 12 == 0 {
        return 74
    }
    return 7
}

private func m30Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 3192 {
        return amount * 27 / 1000
    }
    if amount % 2 == 0 {
        return 82
    }
    return 6
}

private func m30Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1093 {
        return amount * 13 / 1000
    }
    if amount % 2 == 0 {
        return 47
    }
    return 5
}

private func m30Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4438 {
        return amount * 27 / 1000
    }
    if amount % 7 == 0 {
        return 92
    }
    return 6
}

private func m30Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7063 {
        return amount * 28 / 1000
    }
    if amount % 10 == 0 {
        return 7
    }
    return 5
}

private func m30Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2902 {
        return amount * 22 / 1000
    }
    if amount % 7 == 0 {
        return 32
    }
    return 6
}

private func m30Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6470 {
        return amount * 4 / 1000
    }
    if amount % 10 == 0 {
        return 24
    }
    return 1
}

private func m30Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7594 {
        return amount * 7 / 1000
    }
    if amount % 10 == 0 {
        return 86
    }
    return 0
}

private func m30Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2784 {
        return amount * 14 / 1000
    }
    if amount % 8 == 0 {
        return 59
    }
    return 0
}

private func m30Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1063 {
        return amount * 28 / 1000
    }
    if amount % 12 == 0 {
        return 80
    }
    return 4
}

private func m30Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1086 {
        return amount * 20 / 1000
    }
    if amount % 3 == 0 {
        return 33
    }
    return 1
}

private func m30Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 723 {
        return amount * 14 / 1000
    }
    if amount % 5 == 0 {
        return 6
    }
    return 4
}

private func m30Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5503 {
        return amount * 12 / 1000
    }
    if amount % 12 == 0 {
        return 22
    }
    return 1
}

private func calculate(_ req: M30Request) -> M30Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m30Rule1(sub, qty)
    adj += m30Rule2(sub, qty)
    adj += m30Rule3(sub, qty)
    adj += m30Rule4(sub, qty)
    adj += m30Rule5(sub, qty)
    adj += m30Rule6(sub, qty)
    adj += m30Rule7(sub, qty)
    adj += m30Rule8(sub, qty)
    adj += m30Rule9(sub, qty)
    adj += m30Rule10(sub, qty)
    adj += m30Rule11(sub, qty)
    adj += m30Rule12(sub, qty)
    adj += m30Rule13(sub, qty)
    adj += m30Rule14(sub, qty)
    adj += m30Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M30Quote(
        module: 30, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM30(_ router: Router<BasicRequestContext>) {
    router.post("m30/quote") { request, context -> M30Quote in
        calculate(try await request.decode(as: M30Request.self, context: context))
    }
}
