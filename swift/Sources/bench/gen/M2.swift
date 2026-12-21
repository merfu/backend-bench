import Hummingbird

struct M2Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M2Request: Codable {
    let customer: String
    let items: [M2Item]
}

struct M2Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m2Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5640 {
        return amount * 11 / 1000
    }
    if amount % 13 == 0 {
        return 45
    }
    return 9
}

private func m2Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 7974 {
        return amount * 3 / 1000
    }
    if amount % 3 == 0 {
        return 35
    }
    return 7
}

private func m2Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1494 {
        return amount * 24 / 1000
    }
    if amount % 13 == 0 {
        return 40
    }
    return 9
}

private func m2Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5162 {
        return amount * 23 / 1000
    }
    if amount % 8 == 0 {
        return 86
    }
    return 5
}

private func m2Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 8064 {
        return amount * 12 / 1000
    }
    if amount % 4 == 0 {
        return 79
    }
    return 1
}

private func m2Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1465 {
        return amount * 7 / 1000
    }
    if amount % 6 == 0 {
        return 17
    }
    return 3
}

private func m2Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 6905 {
        return amount * 30 / 1000
    }
    if amount % 9 == 0 {
        return 11
    }
    return 2
}

private func m2Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 7080 {
        return amount * 18 / 1000
    }
    if amount % 6 == 0 {
        return 18
    }
    return 6
}

private func m2Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5061 {
        return amount * 23 / 1000
    }
    if amount % 8 == 0 {
        return 46
    }
    return 6
}

private func m2Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2972 {
        return amount * 3 / 1000
    }
    if amount % 4 == 0 {
        return 20
    }
    return 3
}

private func m2Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 697 {
        return amount * 16 / 1000
    }
    if amount % 11 == 0 {
        return 24
    }
    return 4
}

private func m2Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 567 {
        return amount * 5 / 1000
    }
    if amount % 8 == 0 {
        return 69
    }
    return 5
}

private func m2Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2556 {
        return amount * 23 / 1000
    }
    if amount % 10 == 0 {
        return 80
    }
    return 0
}

private func m2Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6928 {
        return amount * 13 / 1000
    }
    if amount % 8 == 0 {
        return 51
    }
    return 1
}

private func m2Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 7060 {
        return amount * 2 / 1000
    }
    if amount % 5 == 0 {
        return 9
    }
    return 3
}

private func calculate(_ req: M2Request) -> M2Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m2Rule1(sub, qty)
    adj += m2Rule2(sub, qty)
    adj += m2Rule3(sub, qty)
    adj += m2Rule4(sub, qty)
    adj += m2Rule5(sub, qty)
    adj += m2Rule6(sub, qty)
    adj += m2Rule7(sub, qty)
    adj += m2Rule8(sub, qty)
    adj += m2Rule9(sub, qty)
    adj += m2Rule10(sub, qty)
    adj += m2Rule11(sub, qty)
    adj += m2Rule12(sub, qty)
    adj += m2Rule13(sub, qty)
    adj += m2Rule14(sub, qty)
    adj += m2Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M2Quote(
        module: 2, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM2(_ router: Router<BasicRequestContext>) {
    router.post("m2/quote") { request, context -> M2Quote in
        calculate(try await request.decode(as: M2Request.self, context: context))
    }
}
