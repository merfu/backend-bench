import Hummingbird

struct M1Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M1Request: Codable {
    let customer: String
    let items: [M1Item]
}

struct M1Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m1Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2971 {
        return amount * 13 / 1000
    }
    if amount % 12 == 0 {
        return 7
    }
    return 1
}

private func m1Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2042 {
        return amount * 12 / 1000
    }
    if amount % 11 == 0 {
        return 8
    }
    return 8
}

private func m1Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1114 {
        return amount * 3 / 1000
    }
    if amount % 8 == 0 {
        return 54
    }
    return 1
}

private func m1Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1986 {
        return amount * 18 / 1000
    }
    if amount % 8 == 0 {
        return 8
    }
    return 9
}

private func m1Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 4157 {
        return amount * 21 / 1000
    }
    if amount % 12 == 0 {
        return 75
    }
    return 0
}

private func m1Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1312 {
        return amount * 8 / 1000
    }
    if amount % 2 == 0 {
        return 72
    }
    return 2
}

private func m1Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7367 {
        return amount * 5 / 1000
    }
    if amount % 10 == 0 {
        return 16
    }
    return 9
}

private func m1Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 3461 {
        return amount * 4 / 1000
    }
    if amount % 11 == 0 {
        return 74
    }
    return 3
}

private func m1Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2096 {
        return amount * 18 / 1000
    }
    if amount % 13 == 0 {
        return 9
    }
    return 9
}

private func m1Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3874 {
        return amount * 16 / 1000
    }
    if amount % 12 == 0 {
        return 69
    }
    return 6
}

private func m1Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8128 {
        return amount * 19 / 1000
    }
    if amount % 9 == 0 {
        return 47
    }
    return 4
}

private func m1Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 3445 {
        return amount * 23 / 1000
    }
    if amount % 5 == 0 {
        return 11
    }
    return 9
}

private func m1Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 8611 {
        return amount * 29 / 1000
    }
    if amount % 7 == 0 {
        return 94
    }
    return 7
}

private func m1Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1699 {
        return amount * 4 / 1000
    }
    if amount % 10 == 0 {
        return 54
    }
    return 2
}

private func m1Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2990 {
        return amount * 30 / 1000
    }
    if amount % 9 == 0 {
        return 54
    }
    return 0
}

private func calculate(_ req: M1Request) -> M1Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m1Rule1(sub, qty)
    adj += m1Rule2(sub, qty)
    adj += m1Rule3(sub, qty)
    adj += m1Rule4(sub, qty)
    adj += m1Rule5(sub, qty)
    adj += m1Rule6(sub, qty)
    adj += m1Rule7(sub, qty)
    adj += m1Rule8(sub, qty)
    adj += m1Rule9(sub, qty)
    adj += m1Rule10(sub, qty)
    adj += m1Rule11(sub, qty)
    adj += m1Rule12(sub, qty)
    adj += m1Rule13(sub, qty)
    adj += m1Rule14(sub, qty)
    adj += m1Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M1Quote(
        module: 1, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM1(_ router: Router<BasicRequestContext>) {
    router.post("m1/quote") { request, context -> M1Quote in
        calculate(try await request.decode(as: M1Request.self, context: context))
    }
}
