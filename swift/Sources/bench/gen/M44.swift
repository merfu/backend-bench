import Hummingbird

struct M44Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M44Request: Codable {
    let customer: String
    let items: [M44Item]
}

struct M44Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m44Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4290 {
        return amount * 12 / 1000
    }
    if amount % 5 == 0 {
        return 42
    }
    return 6
}

private func m44Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5389 {
        return amount * 29 / 1000
    }
    if amount % 9 == 0 {
        return 28
    }
    return 9
}

private func m44Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8321 {
        return amount * 28 / 1000
    }
    if amount % 6 == 0 {
        return 97
    }
    return 2
}

private func m44Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5129 {
        return amount * 3 / 1000
    }
    if amount % 7 == 0 {
        return 1
    }
    return 7
}

private func m44Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 3147 {
        return amount * 11 / 1000
    }
    if amount % 12 == 0 {
        return 79
    }
    return 9
}

private func m44Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 3974 {
        return amount * 19 / 1000
    }
    if amount % 2 == 0 {
        return 27
    }
    return 5
}

private func m44Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7693 {
        return amount * 6 / 1000
    }
    if amount % 8 == 0 {
        return 18
    }
    return 4
}

private func m44Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2327 {
        return amount * 5 / 1000
    }
    if amount % 2 == 0 {
        return 18
    }
    return 4
}

private func m44Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8735 {
        return amount * 24 / 1000
    }
    if amount % 7 == 0 {
        return 13
    }
    return 2
}

private func m44Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 7007 {
        return amount * 3 / 1000
    }
    if amount % 8 == 0 {
        return 44
    }
    return 6
}

private func m44Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 1039 {
        return amount * 19 / 1000
    }
    if amount % 5 == 0 {
        return 26
    }
    return 0
}

private func m44Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2709 {
        return amount * 17 / 1000
    }
    if amount % 11 == 0 {
        return 30
    }
    return 9
}

private func m44Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 2218 {
        return amount * 24 / 1000
    }
    if amount % 2 == 0 {
        return 7
    }
    return 5
}

private func m44Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 2307 {
        return amount * 4 / 1000
    }
    if amount % 9 == 0 {
        return 18
    }
    return 8
}

private func m44Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 542 {
        return amount * 6 / 1000
    }
    if amount % 5 == 0 {
        return 88
    }
    return 8
}

private func calculate(_ req: M44Request) -> M44Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m44Rule1(sub, qty)
    adj += m44Rule2(sub, qty)
    adj += m44Rule3(sub, qty)
    adj += m44Rule4(sub, qty)
    adj += m44Rule5(sub, qty)
    adj += m44Rule6(sub, qty)
    adj += m44Rule7(sub, qty)
    adj += m44Rule8(sub, qty)
    adj += m44Rule9(sub, qty)
    adj += m44Rule10(sub, qty)
    adj += m44Rule11(sub, qty)
    adj += m44Rule12(sub, qty)
    adj += m44Rule13(sub, qty)
    adj += m44Rule14(sub, qty)
    adj += m44Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M44Quote(
        module: 44, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM44(_ router: Router<BasicRequestContext>) {
    router.post("m44/quote") { request, context -> M44Quote in
        calculate(try await request.decode(as: M44Request.self, context: context))
    }
}
