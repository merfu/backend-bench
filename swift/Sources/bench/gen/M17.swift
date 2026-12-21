import Hummingbird

struct M17Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M17Request: Codable {
    let customer: String
    let items: [M17Item]
}

struct M17Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m17Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8501 {
        return amount * 8 / 1000
    }
    if amount % 11 == 0 {
        return 84
    }
    return 0
}

private func m17Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1391 {
        return amount * 1 / 1000
    }
    if amount % 11 == 0 {
        return 46
    }
    return 4
}

private func m17Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6351 {
        return amount * 18 / 1000
    }
    if amount % 5 == 0 {
        return 53
    }
    return 9
}

private func m17Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2690 {
        return amount * 7 / 1000
    }
    if amount % 7 == 0 {
        return 80
    }
    return 7
}

private func m17Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2707 {
        return amount * 1 / 1000
    }
    if amount % 5 == 0 {
        return 91
    }
    return 2
}

private func m17Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2069 {
        return amount * 3 / 1000
    }
    if amount % 12 == 0 {
        return 19
    }
    return 4
}

private func m17Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4829 {
        return amount * 1 / 1000
    }
    if amount % 2 == 0 {
        return 83
    }
    return 8
}

private func m17Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7770 {
        return amount * 20 / 1000
    }
    if amount % 10 == 0 {
        return 94
    }
    return 7
}

private func m17Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 3204 {
        return amount * 29 / 1000
    }
    if amount % 2 == 0 {
        return 6
    }
    return 0
}

private func m17Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 913 {
        return amount * 13 / 1000
    }
    if amount % 4 == 0 {
        return 31
    }
    return 2
}

private func m17Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2218 {
        return amount * 1 / 1000
    }
    if amount % 11 == 0 {
        return 71
    }
    return 3
}

private func m17Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 7269 {
        return amount * 7 / 1000
    }
    if amount % 10 == 0 {
        return 78
    }
    return 8
}

private func m17Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 3361 {
        return amount * 17 / 1000
    }
    if amount % 6 == 0 {
        return 9
    }
    return 4
}

private func m17Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 8330 {
        return amount * 23 / 1000
    }
    if amount % 10 == 0 {
        return 1
    }
    return 6
}

private func m17Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 8122 {
        return amount * 3 / 1000
    }
    if amount % 13 == 0 {
        return 84
    }
    return 7
}

private func calculate(_ req: M17Request) -> M17Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m17Rule1(sub, qty)
    adj += m17Rule2(sub, qty)
    adj += m17Rule3(sub, qty)
    adj += m17Rule4(sub, qty)
    adj += m17Rule5(sub, qty)
    adj += m17Rule6(sub, qty)
    adj += m17Rule7(sub, qty)
    adj += m17Rule8(sub, qty)
    adj += m17Rule9(sub, qty)
    adj += m17Rule10(sub, qty)
    adj += m17Rule11(sub, qty)
    adj += m17Rule12(sub, qty)
    adj += m17Rule13(sub, qty)
    adj += m17Rule14(sub, qty)
    adj += m17Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M17Quote(
        module: 17, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM17(_ router: Router<BasicRequestContext>) {
    router.post("m17/quote") { request, context -> M17Quote in
        calculate(try await request.decode(as: M17Request.self, context: context))
    }
}
