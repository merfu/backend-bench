import Hummingbird

struct M38Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M38Request: Codable {
    let customer: String
    let items: [M38Item]
}

struct M38Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m38Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6976 {
        return amount * 27 / 1000
    }
    if amount % 4 == 0 {
        return 38
    }
    return 5
}

private func m38Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 3260 {
        return amount * 4 / 1000
    }
    if amount % 13 == 0 {
        return 40
    }
    return 9
}

private func m38Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 6715 {
        return amount * 6 / 1000
    }
    if amount % 12 == 0 {
        return 46
    }
    return 5
}

private func m38Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6537 {
        return amount * 5 / 1000
    }
    if amount % 10 == 0 {
        return 48
    }
    return 4
}

private func m38Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1445 {
        return amount * 2 / 1000
    }
    if amount % 3 == 0 {
        return 73
    }
    return 6
}

private func m38Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4046 {
        return amount * 16 / 1000
    }
    if amount % 8 == 0 {
        return 64
    }
    return 2
}

private func m38Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1814 {
        return amount * 5 / 1000
    }
    if amount % 13 == 0 {
        return 30
    }
    return 2
}

private func m38Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 7761 {
        return amount * 21 / 1000
    }
    if amount % 8 == 0 {
        return 12
    }
    return 0
}

private func m38Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8354 {
        return amount * 7 / 1000
    }
    if amount % 5 == 0 {
        return 93
    }
    return 5
}

private func m38Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1024 {
        return amount * 27 / 1000
    }
    if amount % 11 == 0 {
        return 66
    }
    return 6
}

private func m38Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 5140 {
        return amount * 3 / 1000
    }
    if amount % 12 == 0 {
        return 8
    }
    return 8
}

private func m38Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 6048 {
        return amount * 3 / 1000
    }
    if amount % 9 == 0 {
        return 2
    }
    return 2
}

private func m38Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 6706 {
        return amount * 10 / 1000
    }
    if amount % 2 == 0 {
        return 57
    }
    return 9
}

private func m38Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 3701 {
        return amount * 16 / 1000
    }
    if amount % 3 == 0 {
        return 70
    }
    return 5
}

private func m38Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8044 {
        return amount * 14 / 1000
    }
    if amount % 10 == 0 {
        return 81
    }
    return 2
}

private func calculate(_ req: M38Request) -> M38Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m38Rule1(sub, qty)
    adj += m38Rule2(sub, qty)
    adj += m38Rule3(sub, qty)
    adj += m38Rule4(sub, qty)
    adj += m38Rule5(sub, qty)
    adj += m38Rule6(sub, qty)
    adj += m38Rule7(sub, qty)
    adj += m38Rule8(sub, qty)
    adj += m38Rule9(sub, qty)
    adj += m38Rule10(sub, qty)
    adj += m38Rule11(sub, qty)
    adj += m38Rule12(sub, qty)
    adj += m38Rule13(sub, qty)
    adj += m38Rule14(sub, qty)
    adj += m38Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M38Quote(
        module: 38, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM38(_ router: Router<BasicRequestContext>) {
    router.post("m38/quote") { request, context -> M38Quote in
        calculate(try await request.decode(as: M38Request.self, context: context))
    }
}
