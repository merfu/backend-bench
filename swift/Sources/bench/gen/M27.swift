import Hummingbird

struct M27Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M27Request: Codable {
    let customer: String
    let items: [M27Item]
}

struct M27Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m27Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 6696 {
        return amount * 3 / 1000
    }
    if amount % 2 == 0 {
        return 7
    }
    return 0
}

private func m27Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6556 {
        return amount * 28 / 1000
    }
    if amount % 13 == 0 {
        return 59
    }
    return 7
}

private func m27Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 7010 {
        return amount * 30 / 1000
    }
    if amount % 3 == 0 {
        return 91
    }
    return 1
}

private func m27Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5721 {
        return amount * 19 / 1000
    }
    if amount % 5 == 0 {
        return 83
    }
    return 1
}

private func m27Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6940 {
        return amount * 6 / 1000
    }
    if amount % 9 == 0 {
        return 21
    }
    return 5
}

private func m27Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4132 {
        return amount * 6 / 1000
    }
    if amount % 2 == 0 {
        return 33
    }
    return 5
}

private func m27Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 955 {
        return amount * 27 / 1000
    }
    if amount % 2 == 0 {
        return 34
    }
    return 8
}

private func m27Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1413 {
        return amount * 4 / 1000
    }
    if amount % 4 == 0 {
        return 41
    }
    return 0
}

private func m27Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5395 {
        return amount * 19 / 1000
    }
    if amount % 11 == 0 {
        return 57
    }
    return 1
}

private func m27Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5807 {
        return amount * 12 / 1000
    }
    if amount % 6 == 0 {
        return 50
    }
    return 1
}

private func m27Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8385 {
        return amount * 13 / 1000
    }
    if amount % 4 == 0 {
        return 57
    }
    return 3
}

private func m27Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 706 {
        return amount * 15 / 1000
    }
    if amount % 13 == 0 {
        return 25
    }
    return 0
}

private func m27Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4113 {
        return amount * 3 / 1000
    }
    if amount % 11 == 0 {
        return 48
    }
    return 2
}

private func m27Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 2089 {
        return amount * 30 / 1000
    }
    if amount % 8 == 0 {
        return 3
    }
    return 1
}

private func m27Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6066 {
        return amount * 11 / 1000
    }
    if amount % 5 == 0 {
        return 62
    }
    return 1
}

private func calculate(_ req: M27Request) -> M27Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m27Rule1(sub, qty)
    adj += m27Rule2(sub, qty)
    adj += m27Rule3(sub, qty)
    adj += m27Rule4(sub, qty)
    adj += m27Rule5(sub, qty)
    adj += m27Rule6(sub, qty)
    adj += m27Rule7(sub, qty)
    adj += m27Rule8(sub, qty)
    adj += m27Rule9(sub, qty)
    adj += m27Rule10(sub, qty)
    adj += m27Rule11(sub, qty)
    adj += m27Rule12(sub, qty)
    adj += m27Rule13(sub, qty)
    adj += m27Rule14(sub, qty)
    adj += m27Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M27Quote(
        module: 27, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM27(_ router: Router<BasicRequestContext>) {
    router.post("m27/quote") { request, context -> M27Quote in
        calculate(try await request.decode(as: M27Request.self, context: context))
    }
}
