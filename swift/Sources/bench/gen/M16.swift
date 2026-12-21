import Hummingbird

struct M16Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M16Request: Codable {
    let customer: String
    let items: [M16Item]
}

struct M16Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m16Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1587 {
        return amount * 20 / 1000
    }
    if amount % 13 == 0 {
        return 89
    }
    return 1
}

private func m16Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2656 {
        return amount * 29 / 1000
    }
    if amount % 9 == 0 {
        return 37
    }
    return 2
}

private func m16Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1573 {
        return amount * 27 / 1000
    }
    if amount % 7 == 0 {
        return 79
    }
    return 4
}

private func m16Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 5805 {
        return amount * 29 / 1000
    }
    if amount % 11 == 0 {
        return 36
    }
    return 7
}

private func m16Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4664 {
        return amount * 17 / 1000
    }
    if amount % 9 == 0 {
        return 27
    }
    return 9
}

private func m16Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 8790 {
        return amount * 8 / 1000
    }
    if amount % 7 == 0 {
        return 48
    }
    return 0
}

private func m16Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 3483 {
        return amount * 13 / 1000
    }
    if amount % 4 == 0 {
        return 82
    }
    return 4
}

private func m16Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 6674 {
        return amount * 6 / 1000
    }
    if amount % 6 == 0 {
        return 15
    }
    return 8
}

private func m16Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6394 {
        return amount * 28 / 1000
    }
    if amount % 9 == 0 {
        return 72
    }
    return 8
}

private func m16Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 4629 {
        return amount * 18 / 1000
    }
    if amount % 12 == 0 {
        return 51
    }
    return 5
}

private func m16Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6656 {
        return amount * 12 / 1000
    }
    if amount % 11 == 0 {
        return 19
    }
    return 5
}

private func m16Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 1833 {
        return amount * 15 / 1000
    }
    if amount % 5 == 0 {
        return 23
    }
    return 9
}

private func m16Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5355 {
        return amount * 27 / 1000
    }
    if amount % 10 == 0 {
        return 33
    }
    return 4
}

private func m16Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 529 {
        return amount * 24 / 1000
    }
    if amount % 2 == 0 {
        return 29
    }
    return 2
}

private func m16Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7581 {
        return amount * 14 / 1000
    }
    if amount % 10 == 0 {
        return 47
    }
    return 0
}

private func calculate(_ req: M16Request) -> M16Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m16Rule1(sub, qty)
    adj += m16Rule2(sub, qty)
    adj += m16Rule3(sub, qty)
    adj += m16Rule4(sub, qty)
    adj += m16Rule5(sub, qty)
    adj += m16Rule6(sub, qty)
    adj += m16Rule7(sub, qty)
    adj += m16Rule8(sub, qty)
    adj += m16Rule9(sub, qty)
    adj += m16Rule10(sub, qty)
    adj += m16Rule11(sub, qty)
    adj += m16Rule12(sub, qty)
    adj += m16Rule13(sub, qty)
    adj += m16Rule14(sub, qty)
    adj += m16Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M16Quote(
        module: 16, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM16(_ router: Router<BasicRequestContext>) {
    router.post("m16/quote") { request, context -> M16Quote in
        calculate(try await request.decode(as: M16Request.self, context: context))
    }
}
