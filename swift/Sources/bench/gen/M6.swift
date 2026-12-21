import Hummingbird

struct M6Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M6Request: Codable {
    let customer: String
    let items: [M6Item]
}

struct M6Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m6Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 5931 {
        return amount * 17 / 1000
    }
    if amount % 11 == 0 {
        return 38
    }
    return 8
}

private func m6Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 2348 {
        return amount * 30 / 1000
    }
    if amount % 5 == 0 {
        return 14
    }
    return 1
}

private func m6Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 4955 {
        return amount * 2 / 1000
    }
    if amount % 4 == 0 {
        return 35
    }
    return 2
}

private func m6Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4737 {
        return amount * 13 / 1000
    }
    if amount % 4 == 0 {
        return 69
    }
    return 8
}

private func m6Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5858 {
        return amount * 3 / 1000
    }
    if amount % 6 == 0 {
        return 8
    }
    return 2
}

private func m6Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1686 {
        return amount * 9 / 1000
    }
    if amount % 2 == 0 {
        return 82
    }
    return 1
}

private func m6Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1872 {
        return amount * 20 / 1000
    }
    if amount % 5 == 0 {
        return 9
    }
    return 4
}

private func m6Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 7934 {
        return amount * 1 / 1000
    }
    if amount % 7 == 0 {
        return 71
    }
    return 6
}

private func m6Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2617 {
        return amount * 2 / 1000
    }
    if amount % 10 == 0 {
        return 91
    }
    return 3
}

private func m6Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3145 {
        return amount * 9 / 1000
    }
    if amount % 2 == 0 {
        return 24
    }
    return 3
}

private func m6Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5497 {
        return amount * 17 / 1000
    }
    if amount % 5 == 0 {
        return 38
    }
    return 7
}

private func m6Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3414 {
        return amount * 9 / 1000
    }
    if amount % 7 == 0 {
        return 3
    }
    return 4
}

private func m6Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 751 {
        return amount * 1 / 1000
    }
    if amount % 13 == 0 {
        return 65
    }
    return 8
}

private func m6Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 8925 {
        return amount * 16 / 1000
    }
    if amount % 5 == 0 {
        return 58
    }
    return 1
}

private func m6Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 8610 {
        return amount * 18 / 1000
    }
    if amount % 8 == 0 {
        return 65
    }
    return 4
}

private func calculate(_ req: M6Request) -> M6Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m6Rule1(sub, qty)
    adj += m6Rule2(sub, qty)
    adj += m6Rule3(sub, qty)
    adj += m6Rule4(sub, qty)
    adj += m6Rule5(sub, qty)
    adj += m6Rule6(sub, qty)
    adj += m6Rule7(sub, qty)
    adj += m6Rule8(sub, qty)
    adj += m6Rule9(sub, qty)
    adj += m6Rule10(sub, qty)
    adj += m6Rule11(sub, qty)
    adj += m6Rule12(sub, qty)
    adj += m6Rule13(sub, qty)
    adj += m6Rule14(sub, qty)
    adj += m6Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M6Quote(
        module: 6, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM6(_ router: Router<BasicRequestContext>) {
    router.post("m6/quote") { request, context -> M6Quote in
        calculate(try await request.decode(as: M6Request.self, context: context))
    }
}
