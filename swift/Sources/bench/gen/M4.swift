import Hummingbird

struct M4Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M4Request: Codable {
    let customer: String
    let items: [M4Item]
}

struct M4Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m4Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 4112 {
        return amount * 4 / 1000
    }
    if amount % 5 == 0 {
        return 61
    }
    return 3
}

private func m4Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 3848 {
        return amount * 16 / 1000
    }
    if amount % 11 == 0 {
        return 79
    }
    return 0
}

private func m4Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6136 {
        return amount * 26 / 1000
    }
    if amount % 12 == 0 {
        return 11
    }
    return 1
}

private func m4Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 3765 {
        return amount * 16 / 1000
    }
    if amount % 4 == 0 {
        return 56
    }
    return 5
}

private func m4Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6985 {
        return amount * 15 / 1000
    }
    if amount % 8 == 0 {
        return 96
    }
    return 1
}

private func m4Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 3285 {
        return amount * 5 / 1000
    }
    if amount % 2 == 0 {
        return 20
    }
    return 9
}

private func m4Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2894 {
        return amount * 20 / 1000
    }
    if amount % 11 == 0 {
        return 61
    }
    return 5
}

private func m4Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2646 {
        return amount * 1 / 1000
    }
    if amount % 2 == 0 {
        return 93
    }
    return 1
}

private func m4Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2781 {
        return amount * 14 / 1000
    }
    if amount % 5 == 0 {
        return 28
    }
    return 0
}

private func m4Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 3986 {
        return amount * 10 / 1000
    }
    if amount % 10 == 0 {
        return 31
    }
    return 9
}

private func m4Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 4749 {
        return amount * 18 / 1000
    }
    if amount % 8 == 0 {
        return 17
    }
    return 0
}

private func m4Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8006 {
        return amount * 22 / 1000
    }
    if amount % 11 == 0 {
        return 67
    }
    return 6
}

private func m4Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2642 {
        return amount * 18 / 1000
    }
    if amount % 4 == 0 {
        return 68
    }
    return 8
}

private func m4Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7711 {
        return amount * 25 / 1000
    }
    if amount % 4 == 0 {
        return 78
    }
    return 0
}

private func m4Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 3323 {
        return amount * 5 / 1000
    }
    if amount % 9 == 0 {
        return 80
    }
    return 1
}

private func calculate(_ req: M4Request) -> M4Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m4Rule1(sub, qty)
    adj += m4Rule2(sub, qty)
    adj += m4Rule3(sub, qty)
    adj += m4Rule4(sub, qty)
    adj += m4Rule5(sub, qty)
    adj += m4Rule6(sub, qty)
    adj += m4Rule7(sub, qty)
    adj += m4Rule8(sub, qty)
    adj += m4Rule9(sub, qty)
    adj += m4Rule10(sub, qty)
    adj += m4Rule11(sub, qty)
    adj += m4Rule12(sub, qty)
    adj += m4Rule13(sub, qty)
    adj += m4Rule14(sub, qty)
    adj += m4Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M4Quote(
        module: 4, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM4(_ router: Router<BasicRequestContext>) {
    router.post("m4/quote") { request, context -> M4Quote in
        calculate(try await request.decode(as: M4Request.self, context: context))
    }
}
