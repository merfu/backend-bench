import Hummingbird

struct M22Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M22Request: Codable {
    let customer: String
    let items: [M22Item]
}

struct M22Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m22Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 4086 {
        return amount * 26 / 1000
    }
    if amount % 8 == 0 {
        return 60
    }
    return 3
}

private func m22Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2618 {
        return amount * 30 / 1000
    }
    if amount % 3 == 0 {
        return 82
    }
    return 3
}

private func m22Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4202 {
        return amount * 27 / 1000
    }
    if amount % 4 == 0 {
        return 46
    }
    return 6
}

private func m22Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5322 {
        return amount * 25 / 1000
    }
    if amount % 10 == 0 {
        return 84
    }
    return 2
}

private func m22Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6312 {
        return amount * 26 / 1000
    }
    if amount % 5 == 0 {
        return 35
    }
    return 6
}

private func m22Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7481 {
        return amount * 22 / 1000
    }
    if amount % 4 == 0 {
        return 62
    }
    return 0
}

private func m22Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6365 {
        return amount * 8 / 1000
    }
    if amount % 12 == 0 {
        return 39
    }
    return 5
}

private func m22Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8444 {
        return amount * 14 / 1000
    }
    if amount % 11 == 0 {
        return 82
    }
    return 1
}

private func m22Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 3002 {
        return amount * 30 / 1000
    }
    if amount % 6 == 0 {
        return 50
    }
    return 0
}

private func m22Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5819 {
        return amount * 26 / 1000
    }
    if amount % 4 == 0 {
        return 68
    }
    return 5
}

private func m22Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 688 {
        return amount * 7 / 1000
    }
    if amount % 3 == 0 {
        return 84
    }
    return 4
}

private func m22Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2163 {
        return amount * 19 / 1000
    }
    if amount % 4 == 0 {
        return 30
    }
    return 2
}

private func m22Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6176 {
        return amount * 26 / 1000
    }
    if amount % 4 == 0 {
        return 27
    }
    return 6
}

private func m22Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3251 {
        return amount * 20 / 1000
    }
    if amount % 13 == 0 {
        return 78
    }
    return 1
}

private func m22Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5366 {
        return amount * 7 / 1000
    }
    if amount % 9 == 0 {
        return 89
    }
    return 3
}

private func calculate(_ req: M22Request) -> M22Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m22Rule1(sub, qty)
    adj += m22Rule2(sub, qty)
    adj += m22Rule3(sub, qty)
    adj += m22Rule4(sub, qty)
    adj += m22Rule5(sub, qty)
    adj += m22Rule6(sub, qty)
    adj += m22Rule7(sub, qty)
    adj += m22Rule8(sub, qty)
    adj += m22Rule9(sub, qty)
    adj += m22Rule10(sub, qty)
    adj += m22Rule11(sub, qty)
    adj += m22Rule12(sub, qty)
    adj += m22Rule13(sub, qty)
    adj += m22Rule14(sub, qty)
    adj += m22Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M22Quote(
        module: 22, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM22(_ router: Router<BasicRequestContext>) {
    router.post("m22/quote") { request, context -> M22Quote in
        calculate(try await request.decode(as: M22Request.self, context: context))
    }
}
