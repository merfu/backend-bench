import Hummingbird

struct M9Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M9Request: Codable {
    let customer: String
    let items: [M9Item]
}

struct M9Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m9Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8835 {
        return amount * 9 / 1000
    }
    if amount % 3 == 0 {
        return 91
    }
    return 5
}

private func m9Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 8657 {
        return amount * 29 / 1000
    }
    if amount % 9 == 0 {
        return 51
    }
    return 0
}

private func m9Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 558 {
        return amount * 16 / 1000
    }
    if amount % 12 == 0 {
        return 58
    }
    return 6
}

private func m9Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2805 {
        return amount * 14 / 1000
    }
    if amount % 7 == 0 {
        return 49
    }
    return 5
}

private func m9Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5928 {
        return amount * 1 / 1000
    }
    if amount % 7 == 0 {
        return 97
    }
    return 5
}

private func m9Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 2466 {
        return amount * 30 / 1000
    }
    if amount % 5 == 0 {
        return 92
    }
    return 0
}

private func m9Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 4648 {
        return amount * 12 / 1000
    }
    if amount % 3 == 0 {
        return 51
    }
    return 6
}

private func m9Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6409 {
        return amount * 30 / 1000
    }
    if amount % 8 == 0 {
        return 97
    }
    return 4
}

private func m9Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5097 {
        return amount * 4 / 1000
    }
    if amount % 2 == 0 {
        return 85
    }
    return 4
}

private func m9Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4584 {
        return amount * 9 / 1000
    }
    if amount % 8 == 0 {
        return 66
    }
    return 5
}

private func m9Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6616 {
        return amount * 26 / 1000
    }
    if amount % 8 == 0 {
        return 4
    }
    return 6
}

private func m9Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3833 {
        return amount * 24 / 1000
    }
    if amount % 3 == 0 {
        return 7
    }
    return 6
}

private func m9Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2770 {
        return amount * 21 / 1000
    }
    if amount % 6 == 0 {
        return 63
    }
    return 0
}

private func m9Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2585 {
        return amount * 6 / 1000
    }
    if amount % 9 == 0 {
        return 54
    }
    return 5
}

private func m9Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5378 {
        return amount * 9 / 1000
    }
    if amount % 13 == 0 {
        return 95
    }
    return 4
}

private func calculate(_ req: M9Request) -> M9Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m9Rule1(sub, qty)
    adj += m9Rule2(sub, qty)
    adj += m9Rule3(sub, qty)
    adj += m9Rule4(sub, qty)
    adj += m9Rule5(sub, qty)
    adj += m9Rule6(sub, qty)
    adj += m9Rule7(sub, qty)
    adj += m9Rule8(sub, qty)
    adj += m9Rule9(sub, qty)
    adj += m9Rule10(sub, qty)
    adj += m9Rule11(sub, qty)
    adj += m9Rule12(sub, qty)
    adj += m9Rule13(sub, qty)
    adj += m9Rule14(sub, qty)
    adj += m9Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M9Quote(
        module: 9, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM9(_ router: Router<BasicRequestContext>) {
    router.post("m9/quote") { request, context -> M9Quote in
        calculate(try await request.decode(as: M9Request.self, context: context))
    }
}
