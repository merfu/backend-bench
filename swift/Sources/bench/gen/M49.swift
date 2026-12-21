import Hummingbird

struct M49Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M49Request: Codable {
    let customer: String
    let items: [M49Item]
}

struct M49Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m49Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2744 {
        return amount * 28 / 1000
    }
    if amount % 3 == 0 {
        return 77
    }
    return 7
}

private func m49Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 732 {
        return amount * 30 / 1000
    }
    if amount % 13 == 0 {
        return 72
    }
    return 2
}

private func m49Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4117 {
        return amount * 22 / 1000
    }
    if amount % 13 == 0 {
        return 87
    }
    return 4
}

private func m49Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 3104 {
        return amount * 5 / 1000
    }
    if amount % 13 == 0 {
        return 27
    }
    return 8
}

private func m49Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 8129 {
        return amount * 4 / 1000
    }
    if amount % 5 == 0 {
        return 12
    }
    return 0
}

private func m49Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4166 {
        return amount * 22 / 1000
    }
    if amount % 6 == 0 {
        return 91
    }
    return 7
}

private func m49Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 3036 {
        return amount * 28 / 1000
    }
    if amount % 2 == 0 {
        return 90
    }
    return 2
}

private func m49Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3123 {
        return amount * 27 / 1000
    }
    if amount % 9 == 0 {
        return 38
    }
    return 3
}

private func m49Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 3022 {
        return amount * 10 / 1000
    }
    if amount % 6 == 0 {
        return 42
    }
    return 8
}

private func m49Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2988 {
        return amount * 26 / 1000
    }
    if amount % 12 == 0 {
        return 30
    }
    return 6
}

private func m49Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5867 {
        return amount * 13 / 1000
    }
    if amount % 4 == 0 {
        return 83
    }
    return 4
}

private func m49Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2033 {
        return amount * 7 / 1000
    }
    if amount % 9 == 0 {
        return 20
    }
    return 2
}

private func m49Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 5958 {
        return amount * 22 / 1000
    }
    if amount % 8 == 0 {
        return 15
    }
    return 0
}

private func m49Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2500 {
        return amount * 22 / 1000
    }
    if amount % 5 == 0 {
        return 84
    }
    return 8
}

private func m49Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1694 {
        return amount * 10 / 1000
    }
    if amount % 9 == 0 {
        return 45
    }
    return 0
}

private func calculate(_ req: M49Request) -> M49Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m49Rule1(sub, qty)
    adj += m49Rule2(sub, qty)
    adj += m49Rule3(sub, qty)
    adj += m49Rule4(sub, qty)
    adj += m49Rule5(sub, qty)
    adj += m49Rule6(sub, qty)
    adj += m49Rule7(sub, qty)
    adj += m49Rule8(sub, qty)
    adj += m49Rule9(sub, qty)
    adj += m49Rule10(sub, qty)
    adj += m49Rule11(sub, qty)
    adj += m49Rule12(sub, qty)
    adj += m49Rule13(sub, qty)
    adj += m49Rule14(sub, qty)
    adj += m49Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M49Quote(
        module: 49, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM49(_ router: Router<BasicRequestContext>) {
    router.post("m49/quote") { request, context -> M49Quote in
        calculate(try await request.decode(as: M49Request.self, context: context))
    }
}
