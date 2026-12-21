import Hummingbird

struct M21Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M21Request: Codable {
    let customer: String
    let items: [M21Item]
}

struct M21Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m21Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4244 {
        return amount * 22 / 1000
    }
    if amount % 13 == 0 {
        return 84
    }
    return 9
}

private func m21Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 3473 {
        return amount * 21 / 1000
    }
    if amount % 3 == 0 {
        return 59
    }
    return 6
}

private func m21Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 4756 {
        return amount * 21 / 1000
    }
    if amount % 13 == 0 {
        return 13
    }
    return 6
}

private func m21Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7055 {
        return amount * 23 / 1000
    }
    if amount % 13 == 0 {
        return 81
    }
    return 2
}

private func m21Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7439 {
        return amount * 16 / 1000
    }
    if amount % 9 == 0 {
        return 3
    }
    return 9
}

private func m21Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 8991 {
        return amount * 22 / 1000
    }
    if amount % 12 == 0 {
        return 24
    }
    return 5
}

private func m21Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6868 {
        return amount * 27 / 1000
    }
    if amount % 9 == 0 {
        return 14
    }
    return 0
}

private func m21Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 4069 {
        return amount * 6 / 1000
    }
    if amount % 13 == 0 {
        return 26
    }
    return 8
}

private func m21Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2156 {
        return amount * 28 / 1000
    }
    if amount % 11 == 0 {
        return 59
    }
    return 8
}

private func m21Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 8294 {
        return amount * 17 / 1000
    }
    if amount % 2 == 0 {
        return 82
    }
    return 5
}

private func m21Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6117 {
        return amount * 14 / 1000
    }
    if amount % 13 == 0 {
        return 59
    }
    return 3
}

private func m21Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 6930 {
        return amount * 17 / 1000
    }
    if amount % 3 == 0 {
        return 94
    }
    return 9
}

private func m21Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 1427 {
        return amount * 9 / 1000
    }
    if amount % 6 == 0 {
        return 49
    }
    return 6
}

private func m21Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 718 {
        return amount * 3 / 1000
    }
    if amount % 8 == 0 {
        return 54
    }
    return 5
}

private func m21Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2290 {
        return amount * 8 / 1000
    }
    if amount % 6 == 0 {
        return 95
    }
    return 6
}

private func calculate(_ req: M21Request) -> M21Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m21Rule1(sub, qty)
    adj += m21Rule2(sub, qty)
    adj += m21Rule3(sub, qty)
    adj += m21Rule4(sub, qty)
    adj += m21Rule5(sub, qty)
    adj += m21Rule6(sub, qty)
    adj += m21Rule7(sub, qty)
    adj += m21Rule8(sub, qty)
    adj += m21Rule9(sub, qty)
    adj += m21Rule10(sub, qty)
    adj += m21Rule11(sub, qty)
    adj += m21Rule12(sub, qty)
    adj += m21Rule13(sub, qty)
    adj += m21Rule14(sub, qty)
    adj += m21Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M21Quote(
        module: 21, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM21(_ router: Router<BasicRequestContext>) {
    router.post("m21/quote") { request, context -> M21Quote in
        calculate(try await request.decode(as: M21Request.self, context: context))
    }
}
