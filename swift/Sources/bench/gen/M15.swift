import Hummingbird

struct M15Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M15Request: Codable {
    let customer: String
    let items: [M15Item]
}

struct M15Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m15Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 3733 {
        return amount * 10 / 1000
    }
    if amount % 4 == 0 {
        return 6
    }
    return 7
}

private func m15Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 1374 {
        return amount * 20 / 1000
    }
    if amount % 12 == 0 {
        return 50
    }
    return 1
}

private func m15Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4138 {
        return amount * 20 / 1000
    }
    if amount % 8 == 0 {
        return 79
    }
    return 3
}

private func m15Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 3497 {
        return amount * 19 / 1000
    }
    if amount % 5 == 0 {
        return 6
    }
    return 6
}

private func m15Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3063 {
        return amount * 13 / 1000
    }
    if amount % 7 == 0 {
        return 16
    }
    return 2
}

private func m15Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 3655 {
        return amount * 2 / 1000
    }
    if amount % 10 == 0 {
        return 97
    }
    return 0
}

private func m15Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2428 {
        return amount * 13 / 1000
    }
    if amount % 11 == 0 {
        return 59
    }
    return 8
}

private func m15Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7382 {
        return amount * 10 / 1000
    }
    if amount % 11 == 0 {
        return 32
    }
    return 6
}

private func m15Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 6520 {
        return amount * 15 / 1000
    }
    if amount % 10 == 0 {
        return 57
    }
    return 2
}

private func m15Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 557 {
        return amount * 20 / 1000
    }
    if amount % 9 == 0 {
        return 60
    }
    return 3
}

private func m15Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8008 {
        return amount * 27 / 1000
    }
    if amount % 4 == 0 {
        return 61
    }
    return 6
}

private func m15Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1599 {
        return amount * 5 / 1000
    }
    if amount % 7 == 0 {
        return 56
    }
    return 5
}

private func m15Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 7741 {
        return amount * 17 / 1000
    }
    if amount % 10 == 0 {
        return 85
    }
    return 0
}

private func m15Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2634 {
        return amount * 3 / 1000
    }
    if amount % 13 == 0 {
        return 41
    }
    return 8
}

private func m15Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1389 {
        return amount * 25 / 1000
    }
    if amount % 10 == 0 {
        return 49
    }
    return 2
}

private func calculate(_ req: M15Request) -> M15Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m15Rule1(sub, qty)
    adj += m15Rule2(sub, qty)
    adj += m15Rule3(sub, qty)
    adj += m15Rule4(sub, qty)
    adj += m15Rule5(sub, qty)
    adj += m15Rule6(sub, qty)
    adj += m15Rule7(sub, qty)
    adj += m15Rule8(sub, qty)
    adj += m15Rule9(sub, qty)
    adj += m15Rule10(sub, qty)
    adj += m15Rule11(sub, qty)
    adj += m15Rule12(sub, qty)
    adj += m15Rule13(sub, qty)
    adj += m15Rule14(sub, qty)
    adj += m15Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M15Quote(
        module: 15, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM15(_ router: Router<BasicRequestContext>) {
    router.post("m15/quote") { request, context -> M15Quote in
        calculate(try await request.decode(as: M15Request.self, context: context))
    }
}
