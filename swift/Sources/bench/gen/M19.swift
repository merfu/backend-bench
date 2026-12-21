import Hummingbird

struct M19Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M19Request: Codable {
    let customer: String
    let items: [M19Item]
}

struct M19Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m19Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 3870 {
        return amount * 7 / 1000
    }
    if amount % 3 == 0 {
        return 5
    }
    return 0
}

private func m19Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5208 {
        return amount * 16 / 1000
    }
    if amount % 3 == 0 {
        return 17
    }
    return 1
}

private func m19Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5324 {
        return amount * 11 / 1000
    }
    if amount % 7 == 0 {
        return 55
    }
    return 4
}

private func m19Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6249 {
        return amount * 9 / 1000
    }
    if amount % 6 == 0 {
        return 7
    }
    return 5
}

private func m19Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8753 {
        return amount * 16 / 1000
    }
    if amount % 6 == 0 {
        return 80
    }
    return 0
}

private func m19Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1011 {
        return amount * 14 / 1000
    }
    if amount % 10 == 0 {
        return 99
    }
    return 1
}

private func m19Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8183 {
        return amount * 23 / 1000
    }
    if amount % 2 == 0 {
        return 69
    }
    return 9
}

private func m19Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1989 {
        return amount * 19 / 1000
    }
    if amount % 6 == 0 {
        return 22
    }
    return 6
}

private func m19Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3810 {
        return amount * 10 / 1000
    }
    if amount % 2 == 0 {
        return 1
    }
    return 5
}

private func m19Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2067 {
        return amount * 16 / 1000
    }
    if amount % 13 == 0 {
        return 24
    }
    return 7
}

private func m19Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8940 {
        return amount * 9 / 1000
    }
    if amount % 11 == 0 {
        return 21
    }
    return 4
}

private func m19Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4293 {
        return amount * 16 / 1000
    }
    if amount % 4 == 0 {
        return 15
    }
    return 1
}

private func m19Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2213 {
        return amount * 21 / 1000
    }
    if amount % 7 == 0 {
        return 46
    }
    return 1
}

private func m19Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 6965 {
        return amount * 29 / 1000
    }
    if amount % 13 == 0 {
        return 12
    }
    return 6
}

private func m19Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6594 {
        return amount * 7 / 1000
    }
    if amount % 6 == 0 {
        return 34
    }
    return 6
}

private func calculate(_ req: M19Request) -> M19Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m19Rule1(sub, qty)
    adj += m19Rule2(sub, qty)
    adj += m19Rule3(sub, qty)
    adj += m19Rule4(sub, qty)
    adj += m19Rule5(sub, qty)
    adj += m19Rule6(sub, qty)
    adj += m19Rule7(sub, qty)
    adj += m19Rule8(sub, qty)
    adj += m19Rule9(sub, qty)
    adj += m19Rule10(sub, qty)
    adj += m19Rule11(sub, qty)
    adj += m19Rule12(sub, qty)
    adj += m19Rule13(sub, qty)
    adj += m19Rule14(sub, qty)
    adj += m19Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M19Quote(
        module: 19, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM19(_ router: Router<BasicRequestContext>) {
    router.post("m19/quote") { request, context -> M19Quote in
        calculate(try await request.decode(as: M19Request.self, context: context))
    }
}
