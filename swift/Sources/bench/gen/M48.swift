import Hummingbird

struct M48Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M48Request: Codable {
    let customer: String
    let items: [M48Item]
}

struct M48Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m48Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3774 {
        return amount * 23 / 1000
    }
    if amount % 7 == 0 {
        return 62
    }
    return 0
}

private func m48Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 7347 {
        return amount * 27 / 1000
    }
    if amount % 11 == 0 {
        return 18
    }
    return 6
}

private func m48Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2884 {
        return amount * 11 / 1000
    }
    if amount % 7 == 0 {
        return 25
    }
    return 8
}

private func m48Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3549 {
        return amount * 18 / 1000
    }
    if amount % 6 == 0 {
        return 67
    }
    return 4
}

private func m48Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5628 {
        return amount * 13 / 1000
    }
    if amount % 6 == 0 {
        return 85
    }
    return 4
}

private func m48Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6968 {
        return amount * 17 / 1000
    }
    if amount % 8 == 0 {
        return 88
    }
    return 0
}

private func m48Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5488 {
        return amount * 8 / 1000
    }
    if amount % 8 == 0 {
        return 56
    }
    return 8
}

private func m48Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5496 {
        return amount * 7 / 1000
    }
    if amount % 4 == 0 {
        return 7
    }
    return 3
}

private func m48Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6624 {
        return amount * 30 / 1000
    }
    if amount % 9 == 0 {
        return 85
    }
    return 7
}

private func m48Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 6492 {
        return amount * 30 / 1000
    }
    if amount % 7 == 0 {
        return 26
    }
    return 7
}

private func m48Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1338 {
        return amount * 24 / 1000
    }
    if amount % 7 == 0 {
        return 2
    }
    return 8
}

private func m48Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 7199 {
        return amount * 19 / 1000
    }
    if amount % 7 == 0 {
        return 5
    }
    return 4
}

private func m48Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7694 {
        return amount * 10 / 1000
    }
    if amount % 5 == 0 {
        return 91
    }
    return 3
}

private func m48Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 7151 {
        return amount * 30 / 1000
    }
    if amount % 13 == 0 {
        return 57
    }
    return 3
}

private func m48Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1445 {
        return amount * 6 / 1000
    }
    if amount % 8 == 0 {
        return 82
    }
    return 1
}

private func calculate(_ req: M48Request) -> M48Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m48Rule1(sub, qty)
    adj += m48Rule2(sub, qty)
    adj += m48Rule3(sub, qty)
    adj += m48Rule4(sub, qty)
    adj += m48Rule5(sub, qty)
    adj += m48Rule6(sub, qty)
    adj += m48Rule7(sub, qty)
    adj += m48Rule8(sub, qty)
    adj += m48Rule9(sub, qty)
    adj += m48Rule10(sub, qty)
    adj += m48Rule11(sub, qty)
    adj += m48Rule12(sub, qty)
    adj += m48Rule13(sub, qty)
    adj += m48Rule14(sub, qty)
    adj += m48Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M48Quote(
        module: 48, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM48(_ router: Router<BasicRequestContext>) {
    router.post("m48/quote") { request, context -> M48Quote in
        calculate(try await request.decode(as: M48Request.self, context: context))
    }
}
