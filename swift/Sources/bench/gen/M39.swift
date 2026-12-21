import Hummingbird

struct M39Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M39Request: Codable {
    let customer: String
    let items: [M39Item]
}

struct M39Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m39Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1834 {
        return amount * 26 / 1000
    }
    if amount % 2 == 0 {
        return 93
    }
    return 5
}

private func m39Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7399 {
        return amount * 12 / 1000
    }
    if amount % 9 == 0 {
        return 85
    }
    return 2
}

private func m39Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6126 {
        return amount * 17 / 1000
    }
    if amount % 12 == 0 {
        return 4
    }
    return 3
}

private func m39Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7829 {
        return amount * 23 / 1000
    }
    if amount % 3 == 0 {
        return 19
    }
    return 9
}

private func m39Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7321 {
        return amount * 12 / 1000
    }
    if amount % 10 == 0 {
        return 31
    }
    return 9
}

private func m39Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6993 {
        return amount * 9 / 1000
    }
    if amount % 3 == 0 {
        return 30
    }
    return 2
}

private func m39Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2339 {
        return amount * 8 / 1000
    }
    if amount % 6 == 0 {
        return 84
    }
    return 1
}

private func m39Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4621 {
        return amount * 23 / 1000
    }
    if amount % 9 == 0 {
        return 30
    }
    return 8
}

private func m39Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4211 {
        return amount * 18 / 1000
    }
    if amount % 11 == 0 {
        return 90
    }
    return 1
}

private func m39Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1814 {
        return amount * 28 / 1000
    }
    if amount % 8 == 0 {
        return 87
    }
    return 1
}

private func m39Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2700 {
        return amount * 28 / 1000
    }
    if amount % 10 == 0 {
        return 71
    }
    return 8
}

private func m39Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 8940 {
        return amount * 4 / 1000
    }
    if amount % 9 == 0 {
        return 88
    }
    return 6
}

private func m39Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3305 {
        return amount * 7 / 1000
    }
    if amount % 11 == 0 {
        return 61
    }
    return 1
}

private func m39Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 6617 {
        return amount * 25 / 1000
    }
    if amount % 11 == 0 {
        return 8
    }
    return 6
}

private func m39Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1273 {
        return amount * 12 / 1000
    }
    if amount % 2 == 0 {
        return 2
    }
    return 9
}

private func calculate(_ req: M39Request) -> M39Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m39Rule1(sub, qty)
    adj += m39Rule2(sub, qty)
    adj += m39Rule3(sub, qty)
    adj += m39Rule4(sub, qty)
    adj += m39Rule5(sub, qty)
    adj += m39Rule6(sub, qty)
    adj += m39Rule7(sub, qty)
    adj += m39Rule8(sub, qty)
    adj += m39Rule9(sub, qty)
    adj += m39Rule10(sub, qty)
    adj += m39Rule11(sub, qty)
    adj += m39Rule12(sub, qty)
    adj += m39Rule13(sub, qty)
    adj += m39Rule14(sub, qty)
    adj += m39Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M39Quote(
        module: 39, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM39(_ router: Router<BasicRequestContext>) {
    router.post("m39/quote") { request, context -> M39Quote in
        calculate(try await request.decode(as: M39Request.self, context: context))
    }
}
