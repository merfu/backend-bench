import Hummingbird

struct M26Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M26Request: Codable {
    let customer: String
    let items: [M26Item]
}

struct M26Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m26Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2804 {
        return amount * 26 / 1000
    }
    if amount % 11 == 0 {
        return 19
    }
    return 4
}

private func m26Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8691 {
        return amount * 12 / 1000
    }
    if amount % 10 == 0 {
        return 11
    }
    return 8
}

private func m26Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8442 {
        return amount * 26 / 1000
    }
    if amount % 8 == 0 {
        return 26
    }
    return 3
}

private func m26Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1443 {
        return amount * 22 / 1000
    }
    if amount % 8 == 0 {
        return 60
    }
    return 3
}

private func m26Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 653 {
        return amount * 26 / 1000
    }
    if amount % 8 == 0 {
        return 59
    }
    return 8
}

private func m26Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6318 {
        return amount * 25 / 1000
    }
    if amount % 3 == 0 {
        return 30
    }
    return 6
}

private func m26Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 4752 {
        return amount * 29 / 1000
    }
    if amount % 10 == 0 {
        return 42
    }
    return 7
}

private func m26Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3807 {
        return amount * 7 / 1000
    }
    if amount % 5 == 0 {
        return 25
    }
    return 1
}

private func m26Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 5248 {
        return amount * 12 / 1000
    }
    if amount % 11 == 0 {
        return 73
    }
    return 5
}

private func m26Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 8974 {
        return amount * 28 / 1000
    }
    if amount % 4 == 0 {
        return 32
    }
    return 0
}

private func m26Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6628 {
        return amount * 28 / 1000
    }
    if amount % 3 == 0 {
        return 48
    }
    return 7
}

private func m26Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3058 {
        return amount * 11 / 1000
    }
    if amount % 11 == 0 {
        return 4
    }
    return 5
}

private func m26Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 837 {
        return amount * 4 / 1000
    }
    if amount % 2 == 0 {
        return 27
    }
    return 9
}

private func m26Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 3999 {
        return amount * 9 / 1000
    }
    if amount % 6 == 0 {
        return 55
    }
    return 1
}

private func m26Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2644 {
        return amount * 9 / 1000
    }
    if amount % 2 == 0 {
        return 44
    }
    return 3
}

private func calculate(_ req: M26Request) -> M26Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m26Rule1(sub, qty)
    adj += m26Rule2(sub, qty)
    adj += m26Rule3(sub, qty)
    adj += m26Rule4(sub, qty)
    adj += m26Rule5(sub, qty)
    adj += m26Rule6(sub, qty)
    adj += m26Rule7(sub, qty)
    adj += m26Rule8(sub, qty)
    adj += m26Rule9(sub, qty)
    adj += m26Rule10(sub, qty)
    adj += m26Rule11(sub, qty)
    adj += m26Rule12(sub, qty)
    adj += m26Rule13(sub, qty)
    adj += m26Rule14(sub, qty)
    adj += m26Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M26Quote(
        module: 26, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM26(_ router: Router<BasicRequestContext>) {
    router.post("m26/quote") { request, context -> M26Quote in
        calculate(try await request.decode(as: M26Request.self, context: context))
    }
}
