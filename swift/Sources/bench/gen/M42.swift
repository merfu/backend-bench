import Hummingbird

struct M42Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M42Request: Codable {
    let customer: String
    let items: [M42Item]
}

struct M42Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m42Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 5484 {
        return amount * 19 / 1000
    }
    if amount % 7 == 0 {
        return 60
    }
    return 5
}

private func m42Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1609 {
        return amount * 27 / 1000
    }
    if amount % 9 == 0 {
        return 41
    }
    return 2
}

private func m42Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 4719 {
        return amount * 18 / 1000
    }
    if amount % 2 == 0 {
        return 98
    }
    return 2
}

private func m42Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 4381 {
        return amount * 23 / 1000
    }
    if amount % 2 == 0 {
        return 28
    }
    return 0
}

private func m42Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 7838 {
        return amount * 7 / 1000
    }
    if amount % 11 == 0 {
        return 37
    }
    return 8
}

private func m42Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3722 {
        return amount * 8 / 1000
    }
    if amount % 13 == 0 {
        return 8
    }
    return 2
}

private func m42Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1799 {
        return amount * 3 / 1000
    }
    if amount % 11 == 0 {
        return 44
    }
    return 2
}

private func m42Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3583 {
        return amount * 9 / 1000
    }
    if amount % 10 == 0 {
        return 83
    }
    return 0
}

private func m42Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 951 {
        return amount * 7 / 1000
    }
    if amount % 7 == 0 {
        return 42
    }
    return 0
}

private func m42Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 7140 {
        return amount * 20 / 1000
    }
    if amount % 12 == 0 {
        return 44
    }
    return 2
}

private func m42Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7287 {
        return amount * 26 / 1000
    }
    if amount % 2 == 0 {
        return 12
    }
    return 9
}

private func m42Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8599 {
        return amount * 20 / 1000
    }
    if amount % 8 == 0 {
        return 33
    }
    return 7
}

private func m42Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 921 {
        return amount * 30 / 1000
    }
    if amount % 7 == 0 {
        return 73
    }
    return 5
}

private func m42Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7301 {
        return amount * 20 / 1000
    }
    if amount % 13 == 0 {
        return 93
    }
    return 5
}

private func m42Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2031 {
        return amount * 1 / 1000
    }
    if amount % 4 == 0 {
        return 27
    }
    return 2
}

private func calculate(_ req: M42Request) -> M42Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m42Rule1(sub, qty)
    adj += m42Rule2(sub, qty)
    adj += m42Rule3(sub, qty)
    adj += m42Rule4(sub, qty)
    adj += m42Rule5(sub, qty)
    adj += m42Rule6(sub, qty)
    adj += m42Rule7(sub, qty)
    adj += m42Rule8(sub, qty)
    adj += m42Rule9(sub, qty)
    adj += m42Rule10(sub, qty)
    adj += m42Rule11(sub, qty)
    adj += m42Rule12(sub, qty)
    adj += m42Rule13(sub, qty)
    adj += m42Rule14(sub, qty)
    adj += m42Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M42Quote(
        module: 42, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM42(_ router: Router<BasicRequestContext>) {
    router.post("m42/quote") { request, context -> M42Quote in
        calculate(try await request.decode(as: M42Request.self, context: context))
    }
}
