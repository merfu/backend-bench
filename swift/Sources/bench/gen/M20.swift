import Hummingbird

struct M20Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M20Request: Codable {
    let customer: String
    let items: [M20Item]
}

struct M20Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m20Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8711 {
        return amount * 6 / 1000
    }
    if amount % 8 == 0 {
        return 81
    }
    return 3
}

private func m20Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2578 {
        return amount * 18 / 1000
    }
    if amount % 11 == 0 {
        return 97
    }
    return 9
}

private func m20Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6209 {
        return amount * 19 / 1000
    }
    if amount % 7 == 0 {
        return 67
    }
    return 2
}

private func m20Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5797 {
        return amount * 6 / 1000
    }
    if amount % 9 == 0 {
        return 57
    }
    return 4
}

private func m20Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2565 {
        return amount * 11 / 1000
    }
    if amount % 9 == 0 {
        return 83
    }
    return 3
}

private func m20Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3638 {
        return amount * 9 / 1000
    }
    if amount % 6 == 0 {
        return 97
    }
    return 9
}

private func m20Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 3055 {
        return amount * 8 / 1000
    }
    if amount % 13 == 0 {
        return 42
    }
    return 9
}

private func m20Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6211 {
        return amount * 6 / 1000
    }
    if amount % 5 == 0 {
        return 42
    }
    return 3
}

private func m20Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2167 {
        return amount * 6 / 1000
    }
    if amount % 12 == 0 {
        return 14
    }
    return 3
}

private func m20Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 2973 {
        return amount * 5 / 1000
    }
    if amount % 6 == 0 {
        return 94
    }
    return 4
}

private func m20Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4986 {
        return amount * 7 / 1000
    }
    if amount % 3 == 0 {
        return 82
    }
    return 1
}

private func m20Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 3882 {
        return amount * 29 / 1000
    }
    if amount % 8 == 0 {
        return 60
    }
    return 0
}

private func m20Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7037 {
        return amount * 28 / 1000
    }
    if amount % 8 == 0 {
        return 89
    }
    return 3
}

private func m20Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5353 {
        return amount * 15 / 1000
    }
    if amount % 2 == 0 {
        return 19
    }
    return 4
}

private func m20Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 590 {
        return amount * 24 / 1000
    }
    if amount % 5 == 0 {
        return 56
    }
    return 9
}

private func calculate(_ req: M20Request) -> M20Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m20Rule1(sub, qty)
    adj += m20Rule2(sub, qty)
    adj += m20Rule3(sub, qty)
    adj += m20Rule4(sub, qty)
    adj += m20Rule5(sub, qty)
    adj += m20Rule6(sub, qty)
    adj += m20Rule7(sub, qty)
    adj += m20Rule8(sub, qty)
    adj += m20Rule9(sub, qty)
    adj += m20Rule10(sub, qty)
    adj += m20Rule11(sub, qty)
    adj += m20Rule12(sub, qty)
    adj += m20Rule13(sub, qty)
    adj += m20Rule14(sub, qty)
    adj += m20Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M20Quote(
        module: 20, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM20(_ router: Router<BasicRequestContext>) {
    router.post("m20/quote") { request, context -> M20Quote in
        calculate(try await request.decode(as: M20Request.self, context: context))
    }
}
