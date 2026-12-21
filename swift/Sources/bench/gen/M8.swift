import Hummingbird

struct M8Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M8Request: Codable {
    let customer: String
    let items: [M8Item]
}

struct M8Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m8Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4267 {
        return amount * 3 / 1000
    }
    if amount % 2 == 0 {
        return 6
    }
    return 2
}

private func m8Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2218 {
        return amount * 13 / 1000
    }
    if amount % 9 == 0 {
        return 72
    }
    return 0
}

private func m8Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4506 {
        return amount * 16 / 1000
    }
    if amount % 6 == 0 {
        return 1
    }
    return 7
}

private func m8Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 8740 {
        return amount * 29 / 1000
    }
    if amount % 10 == 0 {
        return 12
    }
    return 8
}

private func m8Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 8263 {
        return amount * 9 / 1000
    }
    if amount % 3 == 0 {
        return 34
    }
    return 3
}

private func m8Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4280 {
        return amount * 24 / 1000
    }
    if amount % 12 == 0 {
        return 59
    }
    return 7
}

private func m8Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1757 {
        return amount * 16 / 1000
    }
    if amount % 12 == 0 {
        return 37
    }
    return 0
}

private func m8Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1769 {
        return amount * 20 / 1000
    }
    if amount % 4 == 0 {
        return 43
    }
    return 4
}

private func m8Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2686 {
        return amount * 1 / 1000
    }
    if amount % 9 == 0 {
        return 8
    }
    return 7
}

private func m8Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2130 {
        return amount * 23 / 1000
    }
    if amount % 5 == 0 {
        return 87
    }
    return 7
}

private func m8Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 8962 {
        return amount * 10 / 1000
    }
    if amount % 9 == 0 {
        return 60
    }
    return 7
}

private func m8Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3764 {
        return amount * 10 / 1000
    }
    if amount % 3 == 0 {
        return 61
    }
    return 0
}

private func m8Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 8019 {
        return amount * 3 / 1000
    }
    if amount % 10 == 0 {
        return 58
    }
    return 4
}

private func m8Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 3937 {
        return amount * 30 / 1000
    }
    if amount % 5 == 0 {
        return 10
    }
    return 9
}

private func m8Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 2822 {
        return amount * 24 / 1000
    }
    if amount % 10 == 0 {
        return 34
    }
    return 5
}

private func calculate(_ req: M8Request) -> M8Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m8Rule1(sub, qty)
    adj += m8Rule2(sub, qty)
    adj += m8Rule3(sub, qty)
    adj += m8Rule4(sub, qty)
    adj += m8Rule5(sub, qty)
    adj += m8Rule6(sub, qty)
    adj += m8Rule7(sub, qty)
    adj += m8Rule8(sub, qty)
    adj += m8Rule9(sub, qty)
    adj += m8Rule10(sub, qty)
    adj += m8Rule11(sub, qty)
    adj += m8Rule12(sub, qty)
    adj += m8Rule13(sub, qty)
    adj += m8Rule14(sub, qty)
    adj += m8Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M8Quote(
        module: 8, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM8(_ router: Router<BasicRequestContext>) {
    router.post("m8/quote") { request, context -> M8Quote in
        calculate(try await request.decode(as: M8Request.self, context: context))
    }
}
