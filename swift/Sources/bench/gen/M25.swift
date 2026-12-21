import Hummingbird

struct M25Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M25Request: Codable {
    let customer: String
    let items: [M25Item]
}

struct M25Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m25Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5012 {
        return amount * 24 / 1000
    }
    if amount % 11 == 0 {
        return 32
    }
    return 7
}

private func m25Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 1321 {
        return amount * 12 / 1000
    }
    if amount % 13 == 0 {
        return 92
    }
    return 2
}

private func m25Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5302 {
        return amount * 21 / 1000
    }
    if amount % 10 == 0 {
        return 91
    }
    return 7
}

private func m25Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4662 {
        return amount * 30 / 1000
    }
    if amount % 2 == 0 {
        return 92
    }
    return 0
}

private func m25Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1492 {
        return amount * 1 / 1000
    }
    if amount % 12 == 0 {
        return 88
    }
    return 9
}

private func m25Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6872 {
        return amount * 10 / 1000
    }
    if amount % 6 == 0 {
        return 94
    }
    return 9
}

private func m25Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8468 {
        return amount * 20 / 1000
    }
    if amount % 2 == 0 {
        return 41
    }
    return 5
}

private func m25Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8197 {
        return amount * 22 / 1000
    }
    if amount % 4 == 0 {
        return 19
    }
    return 1
}

private func m25Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 3187 {
        return amount * 21 / 1000
    }
    if amount % 8 == 0 {
        return 62
    }
    return 6
}

private func m25Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4956 {
        return amount * 26 / 1000
    }
    if amount % 11 == 0 {
        return 43
    }
    return 4
}

private func m25Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1493 {
        return amount * 20 / 1000
    }
    if amount % 12 == 0 {
        return 91
    }
    return 9
}

private func m25Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 753 {
        return amount * 27 / 1000
    }
    if amount % 4 == 0 {
        return 77
    }
    return 4
}

private func m25Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4532 {
        return amount * 13 / 1000
    }
    if amount % 8 == 0 {
        return 88
    }
    return 6
}

private func m25Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7893 {
        return amount * 10 / 1000
    }
    if amount % 13 == 0 {
        return 1
    }
    return 5
}

private func m25Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 4891 {
        return amount * 14 / 1000
    }
    if amount % 4 == 0 {
        return 76
    }
    return 0
}

private func calculate(_ req: M25Request) -> M25Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m25Rule1(sub, qty)
    adj += m25Rule2(sub, qty)
    adj += m25Rule3(sub, qty)
    adj += m25Rule4(sub, qty)
    adj += m25Rule5(sub, qty)
    adj += m25Rule6(sub, qty)
    adj += m25Rule7(sub, qty)
    adj += m25Rule8(sub, qty)
    adj += m25Rule9(sub, qty)
    adj += m25Rule10(sub, qty)
    adj += m25Rule11(sub, qty)
    adj += m25Rule12(sub, qty)
    adj += m25Rule13(sub, qty)
    adj += m25Rule14(sub, qty)
    adj += m25Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M25Quote(
        module: 25, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM25(_ router: Router<BasicRequestContext>) {
    router.post("m25/quote") { request, context -> M25Quote in
        calculate(try await request.decode(as: M25Request.self, context: context))
    }
}
