import Hummingbird

struct M11Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M11Request: Codable {
    let customer: String
    let items: [M11Item]
}

struct M11Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m11Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5477 {
        return amount * 5 / 1000
    }
    if amount % 12 == 0 {
        return 33
    }
    return 8
}

private func m11Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 2337 {
        return amount * 4 / 1000
    }
    if amount % 3 == 0 {
        return 39
    }
    return 8
}

private func m11Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6858 {
        return amount * 9 / 1000
    }
    if amount % 5 == 0 {
        return 77
    }
    return 0
}

private func m11Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5440 {
        return amount * 15 / 1000
    }
    if amount % 6 == 0 {
        return 41
    }
    return 3
}

private func m11Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4346 {
        return amount * 18 / 1000
    }
    if amount % 5 == 0 {
        return 4
    }
    return 6
}

private func m11Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1406 {
        return amount * 1 / 1000
    }
    if amount % 5 == 0 {
        return 64
    }
    return 6
}

private func m11Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 4714 {
        return amount * 8 / 1000
    }
    if amount % 12 == 0 {
        return 55
    }
    return 5
}

private func m11Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 8576 {
        return amount * 2 / 1000
    }
    if amount % 13 == 0 {
        return 44
    }
    return 6
}

private func m11Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 6993 {
        return amount * 7 / 1000
    }
    if amount % 2 == 0 {
        return 38
    }
    return 8
}

private func m11Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3862 {
        return amount * 16 / 1000
    }
    if amount % 5 == 0 {
        return 40
    }
    return 3
}

private func m11Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 8120 {
        return amount * 8 / 1000
    }
    if amount % 6 == 0 {
        return 98
    }
    return 4
}

private func m11Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 8622 {
        return amount * 20 / 1000
    }
    if amount % 4 == 0 {
        return 29
    }
    return 7
}

private func m11Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1424 {
        return amount * 20 / 1000
    }
    if amount % 4 == 0 {
        return 51
    }
    return 0
}

private func m11Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 887 {
        return amount * 20 / 1000
    }
    if amount % 4 == 0 {
        return 54
    }
    return 0
}

private func m11Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3516 {
        return amount * 13 / 1000
    }
    if amount % 9 == 0 {
        return 92
    }
    return 5
}

private func calculate(_ req: M11Request) -> M11Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m11Rule1(sub, qty)
    adj += m11Rule2(sub, qty)
    adj += m11Rule3(sub, qty)
    adj += m11Rule4(sub, qty)
    adj += m11Rule5(sub, qty)
    adj += m11Rule6(sub, qty)
    adj += m11Rule7(sub, qty)
    adj += m11Rule8(sub, qty)
    adj += m11Rule9(sub, qty)
    adj += m11Rule10(sub, qty)
    adj += m11Rule11(sub, qty)
    adj += m11Rule12(sub, qty)
    adj += m11Rule13(sub, qty)
    adj += m11Rule14(sub, qty)
    adj += m11Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M11Quote(
        module: 11, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM11(_ router: Router<BasicRequestContext>) {
    router.post("m11/quote") { request, context -> M11Quote in
        calculate(try await request.decode(as: M11Request.self, context: context))
    }
}
