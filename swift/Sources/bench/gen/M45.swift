import Hummingbird

struct M45Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M45Request: Codable {
    let customer: String
    let items: [M45Item]
}

struct M45Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m45Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8703 {
        return amount * 4 / 1000
    }
    if amount % 10 == 0 {
        return 46
    }
    return 7
}

private func m45Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6225 {
        return amount * 7 / 1000
    }
    if amount % 5 == 0 {
        return 94
    }
    return 1
}

private func m45Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 3403 {
        return amount * 1 / 1000
    }
    if amount % 6 == 0 {
        return 35
    }
    return 1
}

private func m45Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3718 {
        return amount * 17 / 1000
    }
    if amount % 2 == 0 {
        return 53
    }
    return 8
}

private func m45Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 4877 {
        return amount * 1 / 1000
    }
    if amount % 7 == 0 {
        return 89
    }
    return 0
}

private func m45Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5122 {
        return amount * 18 / 1000
    }
    if amount % 7 == 0 {
        return 89
    }
    return 6
}

private func m45Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7041 {
        return amount * 14 / 1000
    }
    if amount % 7 == 0 {
        return 70
    }
    return 6
}

private func m45Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 2977 {
        return amount * 13 / 1000
    }
    if amount % 8 == 0 {
        return 53
    }
    return 2
}

private func m45Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4417 {
        return amount * 20 / 1000
    }
    if amount % 10 == 0 {
        return 33
    }
    return 9
}

private func m45Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4444 {
        return amount * 27 / 1000
    }
    if amount % 5 == 0 {
        return 85
    }
    return 1
}

private func m45Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1051 {
        return amount * 30 / 1000
    }
    if amount % 13 == 0 {
        return 7
    }
    return 6
}

private func m45Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5814 {
        return amount * 22 / 1000
    }
    if amount % 12 == 0 {
        return 57
    }
    return 8
}

private func m45Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7962 {
        return amount * 19 / 1000
    }
    if amount % 2 == 0 {
        return 61
    }
    return 7
}

private func m45Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6109 {
        return amount * 19 / 1000
    }
    if amount % 10 == 0 {
        return 49
    }
    return 3
}

private func m45Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 6319 {
        return amount * 23 / 1000
    }
    if amount % 3 == 0 {
        return 51
    }
    return 8
}

private func calculate(_ req: M45Request) -> M45Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m45Rule1(sub, qty)
    adj += m45Rule2(sub, qty)
    adj += m45Rule3(sub, qty)
    adj += m45Rule4(sub, qty)
    adj += m45Rule5(sub, qty)
    adj += m45Rule6(sub, qty)
    adj += m45Rule7(sub, qty)
    adj += m45Rule8(sub, qty)
    adj += m45Rule9(sub, qty)
    adj += m45Rule10(sub, qty)
    adj += m45Rule11(sub, qty)
    adj += m45Rule12(sub, qty)
    adj += m45Rule13(sub, qty)
    adj += m45Rule14(sub, qty)
    adj += m45Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M45Quote(
        module: 45, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM45(_ router: Router<BasicRequestContext>) {
    router.post("m45/quote") { request, context -> M45Quote in
        calculate(try await request.decode(as: M45Request.self, context: context))
    }
}
