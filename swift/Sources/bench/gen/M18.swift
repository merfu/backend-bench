import Hummingbird

struct M18Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M18Request: Codable {
    let customer: String
    let items: [M18Item]
}

struct M18Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m18Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4201 {
        return amount * 4 / 1000
    }
    if amount % 6 == 0 {
        return 30
    }
    return 0
}

private func m18Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5997 {
        return amount * 29 / 1000
    }
    if amount % 13 == 0 {
        return 89
    }
    return 4
}

private func m18Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4857 {
        return amount * 21 / 1000
    }
    if amount % 10 == 0 {
        return 87
    }
    return 6
}

private func m18Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 4846 {
        return amount * 10 / 1000
    }
    if amount % 12 == 0 {
        return 28
    }
    return 1
}

private func m18Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 749 {
        return amount * 6 / 1000
    }
    if amount % 6 == 0 {
        return 31
    }
    return 3
}

private func m18Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 5855 {
        return amount * 7 / 1000
    }
    if amount % 8 == 0 {
        return 43
    }
    return 9
}

private func m18Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6716 {
        return amount * 30 / 1000
    }
    if amount % 12 == 0 {
        return 89
    }
    return 8
}

private func m18Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8235 {
        return amount * 27 / 1000
    }
    if amount % 10 == 0 {
        return 90
    }
    return 0
}

private func m18Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7663 {
        return amount * 24 / 1000
    }
    if amount % 5 == 0 {
        return 74
    }
    return 4
}

private func m18Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6915 {
        return amount * 20 / 1000
    }
    if amount % 11 == 0 {
        return 10
    }
    return 9
}

private func m18Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2869 {
        return amount * 2 / 1000
    }
    if amount % 2 == 0 {
        return 15
    }
    return 1
}

private func m18Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 6150 {
        return amount * 5 / 1000
    }
    if amount % 13 == 0 {
        return 4
    }
    return 0
}

private func m18Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2767 {
        return amount * 23 / 1000
    }
    if amount % 12 == 0 {
        return 82
    }
    return 0
}

private func m18Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1264 {
        return amount * 3 / 1000
    }
    if amount % 11 == 0 {
        return 98
    }
    return 5
}

private func m18Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1580 {
        return amount * 29 / 1000
    }
    if amount % 13 == 0 {
        return 50
    }
    return 1
}

private func calculate(_ req: M18Request) -> M18Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m18Rule1(sub, qty)
    adj += m18Rule2(sub, qty)
    adj += m18Rule3(sub, qty)
    adj += m18Rule4(sub, qty)
    adj += m18Rule5(sub, qty)
    adj += m18Rule6(sub, qty)
    adj += m18Rule7(sub, qty)
    adj += m18Rule8(sub, qty)
    adj += m18Rule9(sub, qty)
    adj += m18Rule10(sub, qty)
    adj += m18Rule11(sub, qty)
    adj += m18Rule12(sub, qty)
    adj += m18Rule13(sub, qty)
    adj += m18Rule14(sub, qty)
    adj += m18Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M18Quote(
        module: 18, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM18(_ router: Router<BasicRequestContext>) {
    router.post("m18/quote") { request, context -> M18Quote in
        calculate(try await request.decode(as: M18Request.self, context: context))
    }
}
