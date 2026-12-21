import Hummingbird

struct M7Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M7Request: Codable {
    let customer: String
    let items: [M7Item]
}

struct M7Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m7Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4261 {
        return amount * 11 / 1000
    }
    if amount % 5 == 0 {
        return 91
    }
    return 2
}

private func m7Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 6194 {
        return amount * 2 / 1000
    }
    if amount % 4 == 0 {
        return 2
    }
    return 1
}

private func m7Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7557 {
        return amount * 6 / 1000
    }
    if amount % 2 == 0 {
        return 11
    }
    return 6
}

private func m7Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5119 {
        return amount * 20 / 1000
    }
    if amount % 5 == 0 {
        return 89
    }
    return 4
}

private func m7Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 8027 {
        return amount * 6 / 1000
    }
    if amount % 4 == 0 {
        return 35
    }
    return 7
}

private func m7Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4812 {
        return amount * 12 / 1000
    }
    if amount % 7 == 0 {
        return 71
    }
    return 5
}

private func m7Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1064 {
        return amount * 29 / 1000
    }
    if amount % 6 == 0 {
        return 28
    }
    return 5
}

private func m7Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 517 {
        return amount * 11 / 1000
    }
    if amount % 8 == 0 {
        return 11
    }
    return 7
}

private func m7Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 8737 {
        return amount * 21 / 1000
    }
    if amount % 5 == 0 {
        return 32
    }
    return 8
}

private func m7Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1988 {
        return amount * 9 / 1000
    }
    if amount % 3 == 0 {
        return 19
    }
    return 6
}

private func m7Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6954 {
        return amount * 1 / 1000
    }
    if amount % 6 == 0 {
        return 39
    }
    return 3
}

private func m7Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3043 {
        return amount * 22 / 1000
    }
    if amount % 13 == 0 {
        return 77
    }
    return 6
}

private func m7Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8596 {
        return amount * 5 / 1000
    }
    if amount % 6 == 0 {
        return 93
    }
    return 9
}

private func m7Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 1217 {
        return amount * 27 / 1000
    }
    if amount % 13 == 0 {
        return 66
    }
    return 6
}

private func m7Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2782 {
        return amount * 30 / 1000
    }
    if amount % 10 == 0 {
        return 97
    }
    return 8
}

private func calculate(_ req: M7Request) -> M7Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m7Rule1(sub, qty)
    adj += m7Rule2(sub, qty)
    adj += m7Rule3(sub, qty)
    adj += m7Rule4(sub, qty)
    adj += m7Rule5(sub, qty)
    adj += m7Rule6(sub, qty)
    adj += m7Rule7(sub, qty)
    adj += m7Rule8(sub, qty)
    adj += m7Rule9(sub, qty)
    adj += m7Rule10(sub, qty)
    adj += m7Rule11(sub, qty)
    adj += m7Rule12(sub, qty)
    adj += m7Rule13(sub, qty)
    adj += m7Rule14(sub, qty)
    adj += m7Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M7Quote(
        module: 7, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM7(_ router: Router<BasicRequestContext>) {
    router.post("m7/quote") { request, context -> M7Quote in
        calculate(try await request.decode(as: M7Request.self, context: context))
    }
}
