import Hummingbird

struct M3Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M3Request: Codable {
    let customer: String
    let items: [M3Item]
}

struct M3Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m3Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 3159 {
        return amount * 4 / 1000
    }
    if amount % 7 == 0 {
        return 77
    }
    return 0
}

private func m3Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 503 {
        return amount * 19 / 1000
    }
    if amount % 4 == 0 {
        return 69
    }
    return 1
}

private func m3Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 917 {
        return amount * 3 / 1000
    }
    if amount % 5 == 0 {
        return 79
    }
    return 6
}

private func m3Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4632 {
        return amount * 12 / 1000
    }
    if amount % 11 == 0 {
        return 47
    }
    return 7
}

private func m3Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 2389 {
        return amount * 28 / 1000
    }
    if amount % 9 == 0 {
        return 60
    }
    return 7
}

private func m3Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5609 {
        return amount * 3 / 1000
    }
    if amount % 4 == 0 {
        return 14
    }
    return 5
}

private func m3Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 8341 {
        return amount * 27 / 1000
    }
    if amount % 13 == 0 {
        return 21
    }
    return 8
}

private func m3Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3862 {
        return amount * 17 / 1000
    }
    if amount % 7 == 0 {
        return 19
    }
    return 8
}

private func m3Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5383 {
        return amount * 21 / 1000
    }
    if amount % 3 == 0 {
        return 90
    }
    return 4
}

private func m3Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6508 {
        return amount * 30 / 1000
    }
    if amount % 4 == 0 {
        return 46
    }
    return 3
}

private func m3Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8736 {
        return amount * 11 / 1000
    }
    if amount % 12 == 0 {
        return 29
    }
    return 9
}

private func m3Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4422 {
        return amount * 27 / 1000
    }
    if amount % 8 == 0 {
        return 95
    }
    return 3
}

private func m3Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 8980 {
        return amount * 16 / 1000
    }
    if amount % 7 == 0 {
        return 94
    }
    return 0
}

private func m3Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5077 {
        return amount * 16 / 1000
    }
    if amount % 6 == 0 {
        return 25
    }
    return 9
}

private func m3Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7827 {
        return amount * 26 / 1000
    }
    if amount % 13 == 0 {
        return 45
    }
    return 5
}

private func calculate(_ req: M3Request) -> M3Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m3Rule1(sub, qty)
    adj += m3Rule2(sub, qty)
    adj += m3Rule3(sub, qty)
    adj += m3Rule4(sub, qty)
    adj += m3Rule5(sub, qty)
    adj += m3Rule6(sub, qty)
    adj += m3Rule7(sub, qty)
    adj += m3Rule8(sub, qty)
    adj += m3Rule9(sub, qty)
    adj += m3Rule10(sub, qty)
    adj += m3Rule11(sub, qty)
    adj += m3Rule12(sub, qty)
    adj += m3Rule13(sub, qty)
    adj += m3Rule14(sub, qty)
    adj += m3Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M3Quote(
        module: 3, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM3(_ router: Router<BasicRequestContext>) {
    router.post("m3/quote") { request, context -> M3Quote in
        calculate(try await request.decode(as: M3Request.self, context: context))
    }
}
