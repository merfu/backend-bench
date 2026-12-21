import Hummingbird

struct M10Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M10Request: Codable {
    let customer: String
    let items: [M10Item]
}

struct M10Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m10Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4410 {
        return amount * 10 / 1000
    }
    if amount % 9 == 0 {
        return 72
    }
    return 6
}

private func m10Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3241 {
        return amount * 21 / 1000
    }
    if amount % 4 == 0 {
        return 10
    }
    return 3
}

private func m10Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8644 {
        return amount * 18 / 1000
    }
    if amount % 5 == 0 {
        return 58
    }
    return 5
}

private func m10Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 7502 {
        return amount * 5 / 1000
    }
    if amount % 10 == 0 {
        return 25
    }
    return 3
}

private func m10Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3362 {
        return amount * 11 / 1000
    }
    if amount % 10 == 0 {
        return 12
    }
    return 5
}

private func m10Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6534 {
        return amount * 9 / 1000
    }
    if amount % 11 == 0 {
        return 26
    }
    return 0
}

private func m10Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 6772 {
        return amount * 14 / 1000
    }
    if amount % 13 == 0 {
        return 68
    }
    return 3
}

private func m10Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4927 {
        return amount * 11 / 1000
    }
    if amount % 2 == 0 {
        return 64
    }
    return 4
}

private func m10Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2562 {
        return amount * 22 / 1000
    }
    if amount % 10 == 0 {
        return 68
    }
    return 3
}

private func m10Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 4940 {
        return amount * 29 / 1000
    }
    if amount % 5 == 0 {
        return 50
    }
    return 6
}

private func m10Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 7575 {
        return amount * 10 / 1000
    }
    if amount % 2 == 0 {
        return 17
    }
    return 0
}

private func m10Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 8254 {
        return amount * 19 / 1000
    }
    if amount % 9 == 0 {
        return 1
    }
    return 1
}

private func m10Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 8170 {
        return amount * 15 / 1000
    }
    if amount % 5 == 0 {
        return 14
    }
    return 3
}

private func m10Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2991 {
        return amount * 17 / 1000
    }
    if amount % 12 == 0 {
        return 14
    }
    return 7
}

private func m10Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1147 {
        return amount * 1 / 1000
    }
    if amount % 4 == 0 {
        return 30
    }
    return 9
}

private func calculate(_ req: M10Request) -> M10Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m10Rule1(sub, qty)
    adj += m10Rule2(sub, qty)
    adj += m10Rule3(sub, qty)
    adj += m10Rule4(sub, qty)
    adj += m10Rule5(sub, qty)
    adj += m10Rule6(sub, qty)
    adj += m10Rule7(sub, qty)
    adj += m10Rule8(sub, qty)
    adj += m10Rule9(sub, qty)
    adj += m10Rule10(sub, qty)
    adj += m10Rule11(sub, qty)
    adj += m10Rule12(sub, qty)
    adj += m10Rule13(sub, qty)
    adj += m10Rule14(sub, qty)
    adj += m10Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M10Quote(
        module: 10, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM10(_ router: Router<BasicRequestContext>) {
    router.post("m10/quote") { request, context -> M10Quote in
        calculate(try await request.decode(as: M10Request.self, context: context))
    }
}
