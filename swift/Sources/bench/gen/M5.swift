import Hummingbird

struct M5Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M5Request: Codable {
    let customer: String
    let items: [M5Item]
}

struct M5Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m5Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1511 {
        return amount * 11 / 1000
    }
    if amount % 12 == 0 {
        return 67
    }
    return 8
}

private func m5Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8405 {
        return amount * 26 / 1000
    }
    if amount % 3 == 0 {
        return 72
    }
    return 0
}

private func m5Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 3634 {
        return amount * 9 / 1000
    }
    if amount % 2 == 0 {
        return 99
    }
    return 1
}

private func m5Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 7908 {
        return amount * 18 / 1000
    }
    if amount % 2 == 0 {
        return 98
    }
    return 1
}

private func m5Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5834 {
        return amount * 20 / 1000
    }
    if amount % 10 == 0 {
        return 78
    }
    return 8
}

private func m5Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5041 {
        return amount * 15 / 1000
    }
    if amount % 10 == 0 {
        return 69
    }
    return 7
}

private func m5Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 4557 {
        return amount * 23 / 1000
    }
    if amount % 10 == 0 {
        return 34
    }
    return 8
}

private func m5Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7832 {
        return amount * 5 / 1000
    }
    if amount % 8 == 0 {
        return 16
    }
    return 6
}

private func m5Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5677 {
        return amount * 3 / 1000
    }
    if amount % 12 == 0 {
        return 31
    }
    return 6
}

private func m5Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3984 {
        return amount * 22 / 1000
    }
    if amount % 6 == 0 {
        return 16
    }
    return 2
}

private func m5Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2842 {
        return amount * 9 / 1000
    }
    if amount % 4 == 0 {
        return 60
    }
    return 3
}

private func m5Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 7025 {
        return amount * 29 / 1000
    }
    if amount % 9 == 0 {
        return 21
    }
    return 3
}

private func m5Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 7570 {
        return amount * 17 / 1000
    }
    if amount % 8 == 0 {
        return 44
    }
    return 6
}

private func m5Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6342 {
        return amount * 11 / 1000
    }
    if amount % 3 == 0 {
        return 93
    }
    return 5
}

private func m5Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6037 {
        return amount * 18 / 1000
    }
    if amount % 9 == 0 {
        return 57
    }
    return 0
}

private func calculate(_ req: M5Request) -> M5Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m5Rule1(sub, qty)
    adj += m5Rule2(sub, qty)
    adj += m5Rule3(sub, qty)
    adj += m5Rule4(sub, qty)
    adj += m5Rule5(sub, qty)
    adj += m5Rule6(sub, qty)
    adj += m5Rule7(sub, qty)
    adj += m5Rule8(sub, qty)
    adj += m5Rule9(sub, qty)
    adj += m5Rule10(sub, qty)
    adj += m5Rule11(sub, qty)
    adj += m5Rule12(sub, qty)
    adj += m5Rule13(sub, qty)
    adj += m5Rule14(sub, qty)
    adj += m5Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M5Quote(
        module: 5, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM5(_ router: Router<BasicRequestContext>) {
    router.post("m5/quote") { request, context -> M5Quote in
        calculate(try await request.decode(as: M5Request.self, context: context))
    }
}
