import Hummingbird

struct M46Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M46Request: Codable {
    let customer: String
    let items: [M46Item]
}

struct M46Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m46Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5777 {
        return amount * 3 / 1000
    }
    if amount % 12 == 0 {
        return 70
    }
    return 3
}

private func m46Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 4797 {
        return amount * 30 / 1000
    }
    if amount % 9 == 0 {
        return 93
    }
    return 5
}

private func m46Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8308 {
        return amount * 19 / 1000
    }
    if amount % 5 == 0 {
        return 19
    }
    return 1
}

private func m46Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6465 {
        return amount * 17 / 1000
    }
    if amount % 5 == 0 {
        return 68
    }
    return 2
}

private func m46Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 4409 {
        return amount * 22 / 1000
    }
    if amount % 4 == 0 {
        return 20
    }
    return 7
}

private func m46Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 1208 {
        return amount * 11 / 1000
    }
    if amount % 8 == 0 {
        return 47
    }
    return 6
}

private func m46Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 7217 {
        return amount * 5 / 1000
    }
    if amount % 13 == 0 {
        return 33
    }
    return 6
}

private func m46Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6476 {
        return amount * 12 / 1000
    }
    if amount % 12 == 0 {
        return 67
    }
    return 8
}

private func m46Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7918 {
        return amount * 22 / 1000
    }
    if amount % 3 == 0 {
        return 36
    }
    return 6
}

private func m46Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7810 {
        return amount * 23 / 1000
    }
    if amount % 3 == 0 {
        return 58
    }
    return 7
}

private func m46Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8976 {
        return amount * 5 / 1000
    }
    if amount % 2 == 0 {
        return 88
    }
    return 2
}

private func m46Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8508 {
        return amount * 17 / 1000
    }
    if amount % 12 == 0 {
        return 31
    }
    return 9
}

private func m46Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 6072 {
        return amount * 26 / 1000
    }
    if amount % 8 == 0 {
        return 33
    }
    return 0
}

private func m46Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3790 {
        return amount * 1 / 1000
    }
    if amount % 11 == 0 {
        return 34
    }
    return 0
}

private func m46Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 5522 {
        return amount * 23 / 1000
    }
    if amount % 10 == 0 {
        return 36
    }
    return 5
}

private func calculate(_ req: M46Request) -> M46Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m46Rule1(sub, qty)
    adj += m46Rule2(sub, qty)
    adj += m46Rule3(sub, qty)
    adj += m46Rule4(sub, qty)
    adj += m46Rule5(sub, qty)
    adj += m46Rule6(sub, qty)
    adj += m46Rule7(sub, qty)
    adj += m46Rule8(sub, qty)
    adj += m46Rule9(sub, qty)
    adj += m46Rule10(sub, qty)
    adj += m46Rule11(sub, qty)
    adj += m46Rule12(sub, qty)
    adj += m46Rule13(sub, qty)
    adj += m46Rule14(sub, qty)
    adj += m46Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M46Quote(
        module: 46, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM46(_ router: Router<BasicRequestContext>) {
    router.post("m46/quote") { request, context -> M46Quote in
        calculate(try await request.decode(as: M46Request.self, context: context))
    }
}
