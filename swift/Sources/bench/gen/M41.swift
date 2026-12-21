import Hummingbird

struct M41Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M41Request: Codable {
    let customer: String
    let items: [M41Item]
}

struct M41Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m41Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3963 {
        return amount * 6 / 1000
    }
    if amount % 7 == 0 {
        return 94
    }
    return 7
}

private func m41Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8174 {
        return amount * 13 / 1000
    }
    if amount % 7 == 0 {
        return 41
    }
    return 0
}

private func m41Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8420 {
        return amount * 11 / 1000
    }
    if amount % 5 == 0 {
        return 3
    }
    return 3
}

private func m41Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1243 {
        return amount * 21 / 1000
    }
    if amount % 4 == 0 {
        return 94
    }
    return 2
}

private func m41Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6798 {
        return amount * 9 / 1000
    }
    if amount % 3 == 0 {
        return 65
    }
    return 4
}

private func m41Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2778 {
        return amount * 23 / 1000
    }
    if amount % 2 == 0 {
        return 72
    }
    return 1
}

private func m41Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7483 {
        return amount * 21 / 1000
    }
    if amount % 11 == 0 {
        return 82
    }
    return 1
}

private func m41Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 5113 {
        return amount * 26 / 1000
    }
    if amount % 5 == 0 {
        return 19
    }
    return 1
}

private func m41Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6095 {
        return amount * 24 / 1000
    }
    if amount % 7 == 0 {
        return 66
    }
    return 3
}

private func m41Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7151 {
        return amount * 11 / 1000
    }
    if amount % 2 == 0 {
        return 91
    }
    return 5
}

private func m41Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8388 {
        return amount * 17 / 1000
    }
    if amount % 7 == 0 {
        return 32
    }
    return 3
}

private func m41Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2970 {
        return amount * 5 / 1000
    }
    if amount % 5 == 0 {
        return 1
    }
    return 7
}

private func m41Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 7799 {
        return amount * 13 / 1000
    }
    if amount % 11 == 0 {
        return 99
    }
    return 4
}

private func m41Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 1586 {
        return amount * 5 / 1000
    }
    if amount % 6 == 0 {
        return 93
    }
    return 4
}

private func m41Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6078 {
        return amount * 3 / 1000
    }
    if amount % 5 == 0 {
        return 75
    }
    return 1
}

private func calculate(_ req: M41Request) -> M41Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m41Rule1(sub, qty)
    adj += m41Rule2(sub, qty)
    adj += m41Rule3(sub, qty)
    adj += m41Rule4(sub, qty)
    adj += m41Rule5(sub, qty)
    adj += m41Rule6(sub, qty)
    adj += m41Rule7(sub, qty)
    adj += m41Rule8(sub, qty)
    adj += m41Rule9(sub, qty)
    adj += m41Rule10(sub, qty)
    adj += m41Rule11(sub, qty)
    adj += m41Rule12(sub, qty)
    adj += m41Rule13(sub, qty)
    adj += m41Rule14(sub, qty)
    adj += m41Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M41Quote(
        module: 41, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM41(_ router: Router<BasicRequestContext>) {
    router.post("m41/quote") { request, context -> M41Quote in
        calculate(try await request.decode(as: M41Request.self, context: context))
    }
}
