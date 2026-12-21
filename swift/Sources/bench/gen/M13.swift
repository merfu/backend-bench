import Hummingbird

struct M13Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M13Request: Codable {
    let customer: String
    let items: [M13Item]
}

struct M13Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m13Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4368 {
        return amount * 11 / 1000
    }
    if amount % 7 == 0 {
        return 59
    }
    return 5
}

private func m13Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 8886 {
        return amount * 7 / 1000
    }
    if amount % 8 == 0 {
        return 97
    }
    return 2
}

private func m13Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7180 {
        return amount * 3 / 1000
    }
    if amount % 12 == 0 {
        return 5
    }
    return 7
}

private func m13Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5837 {
        return amount * 6 / 1000
    }
    if amount % 8 == 0 {
        return 14
    }
    return 1
}

private func m13Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1877 {
        return amount * 7 / 1000
    }
    if amount % 3 == 0 {
        return 54
    }
    return 7
}

private func m13Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 3337 {
        return amount * 8 / 1000
    }
    if amount % 4 == 0 {
        return 54
    }
    return 7
}

private func m13Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2485 {
        return amount * 25 / 1000
    }
    if amount % 6 == 0 {
        return 38
    }
    return 4
}

private func m13Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6610 {
        return amount * 9 / 1000
    }
    if amount % 13 == 0 {
        return 34
    }
    return 3
}

private func m13Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4553 {
        return amount * 6 / 1000
    }
    if amount % 5 == 0 {
        return 31
    }
    return 2
}

private func m13Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 3584 {
        return amount * 11 / 1000
    }
    if amount % 3 == 0 {
        return 51
    }
    return 4
}

private func m13Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 8812 {
        return amount * 17 / 1000
    }
    if amount % 5 == 0 {
        return 84
    }
    return 1
}

private func m13Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1106 {
        return amount * 4 / 1000
    }
    if amount % 2 == 0 {
        return 61
    }
    return 3
}

private func m13Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6625 {
        return amount * 2 / 1000
    }
    if amount % 6 == 0 {
        return 30
    }
    return 1
}

private func m13Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3605 {
        return amount * 20 / 1000
    }
    if amount % 11 == 0 {
        return 25
    }
    return 1
}

private func m13Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8899 {
        return amount * 28 / 1000
    }
    if amount % 4 == 0 {
        return 58
    }
    return 9
}

private func calculate(_ req: M13Request) -> M13Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m13Rule1(sub, qty)
    adj += m13Rule2(sub, qty)
    adj += m13Rule3(sub, qty)
    adj += m13Rule4(sub, qty)
    adj += m13Rule5(sub, qty)
    adj += m13Rule6(sub, qty)
    adj += m13Rule7(sub, qty)
    adj += m13Rule8(sub, qty)
    adj += m13Rule9(sub, qty)
    adj += m13Rule10(sub, qty)
    adj += m13Rule11(sub, qty)
    adj += m13Rule12(sub, qty)
    adj += m13Rule13(sub, qty)
    adj += m13Rule14(sub, qty)
    adj += m13Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M13Quote(
        module: 13, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM13(_ router: Router<BasicRequestContext>) {
    router.post("m13/quote") { request, context -> M13Quote in
        calculate(try await request.decode(as: M13Request.self, context: context))
    }
}
