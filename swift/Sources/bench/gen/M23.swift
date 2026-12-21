import Hummingbird

struct M23Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M23Request: Codable {
    let customer: String
    let items: [M23Item]
}

struct M23Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m23Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1788 {
        return amount * 24 / 1000
    }
    if amount % 9 == 0 {
        return 86
    }
    return 1
}

private func m23Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2440 {
        return amount * 9 / 1000
    }
    if amount % 8 == 0 {
        return 30
    }
    return 2
}

private func m23Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8578 {
        return amount * 18 / 1000
    }
    if amount % 2 == 0 {
        return 62
    }
    return 7
}

private func m23Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8550 {
        return amount * 8 / 1000
    }
    if amount % 9 == 0 {
        return 22
    }
    return 8
}

private func m23Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3127 {
        return amount * 27 / 1000
    }
    if amount % 7 == 0 {
        return 60
    }
    return 9
}

private func m23Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5363 {
        return amount * 27 / 1000
    }
    if amount % 9 == 0 {
        return 48
    }
    return 6
}

private func m23Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1735 {
        return amount * 6 / 1000
    }
    if amount % 12 == 0 {
        return 47
    }
    return 0
}

private func m23Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1251 {
        return amount * 22 / 1000
    }
    if amount % 13 == 0 {
        return 43
    }
    return 1
}

private func m23Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8432 {
        return amount * 16 / 1000
    }
    if amount % 4 == 0 {
        return 5
    }
    return 3
}

private func m23Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 2579 {
        return amount * 11 / 1000
    }
    if amount % 3 == 0 {
        return 85
    }
    return 5
}

private func m23Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8274 {
        return amount * 25 / 1000
    }
    if amount % 10 == 0 {
        return 71
    }
    return 3
}

private func m23Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7630 {
        return amount * 11 / 1000
    }
    if amount % 8 == 0 {
        return 33
    }
    return 8
}

private func m23Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5237 {
        return amount * 10 / 1000
    }
    if amount % 7 == 0 {
        return 64
    }
    return 6
}

private func m23Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8753 {
        return amount * 9 / 1000
    }
    if amount % 10 == 0 {
        return 45
    }
    return 3
}

private func m23Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2432 {
        return amount * 11 / 1000
    }
    if amount % 5 == 0 {
        return 41
    }
    return 4
}

private func calculate(_ req: M23Request) -> M23Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m23Rule1(sub, qty)
    adj += m23Rule2(sub, qty)
    adj += m23Rule3(sub, qty)
    adj += m23Rule4(sub, qty)
    adj += m23Rule5(sub, qty)
    adj += m23Rule6(sub, qty)
    adj += m23Rule7(sub, qty)
    adj += m23Rule8(sub, qty)
    adj += m23Rule9(sub, qty)
    adj += m23Rule10(sub, qty)
    adj += m23Rule11(sub, qty)
    adj += m23Rule12(sub, qty)
    adj += m23Rule13(sub, qty)
    adj += m23Rule14(sub, qty)
    adj += m23Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M23Quote(
        module: 23, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM23(_ router: Router<BasicRequestContext>) {
    router.post("m23/quote") { request, context -> M23Quote in
        calculate(try await request.decode(as: M23Request.self, context: context))
    }
}
