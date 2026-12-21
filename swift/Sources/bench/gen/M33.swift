import Hummingbird

struct M33Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M33Request: Codable {
    let customer: String
    let items: [M33Item]
}

struct M33Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m33Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 7711 {
        return amount * 25 / 1000
    }
    if amount % 11 == 0 {
        return 76
    }
    return 5
}

private func m33Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2011 {
        return amount * 6 / 1000
    }
    if amount % 7 == 0 {
        return 41
    }
    return 5
}

private func m33Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5589 {
        return amount * 17 / 1000
    }
    if amount % 4 == 0 {
        return 15
    }
    return 4
}

private func m33Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8837 {
        return amount * 29 / 1000
    }
    if amount % 8 == 0 {
        return 81
    }
    return 2
}

private func m33Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5250 {
        return amount * 27 / 1000
    }
    if amount % 10 == 0 {
        return 27
    }
    return 8
}

private func m33Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7254 {
        return amount * 6 / 1000
    }
    if amount % 2 == 0 {
        return 81
    }
    return 9
}

private func m33Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6286 {
        return amount * 19 / 1000
    }
    if amount % 12 == 0 {
        return 82
    }
    return 0
}

private func m33Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 675 {
        return amount * 26 / 1000
    }
    if amount % 2 == 0 {
        return 40
    }
    return 8
}

private func m33Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5488 {
        return amount * 13 / 1000
    }
    if amount % 3 == 0 {
        return 76
    }
    return 0
}

private func m33Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3721 {
        return amount * 6 / 1000
    }
    if amount % 9 == 0 {
        return 99
    }
    return 8
}

private func m33Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 8926 {
        return amount * 5 / 1000
    }
    if amount % 11 == 0 {
        return 26
    }
    return 6
}

private func m33Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 2881 {
        return amount * 6 / 1000
    }
    if amount % 10 == 0 {
        return 98
    }
    return 8
}

private func m33Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 975 {
        return amount * 4 / 1000
    }
    if amount % 3 == 0 {
        return 22
    }
    return 8
}

private func m33Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8159 {
        return amount * 20 / 1000
    }
    if amount % 8 == 0 {
        return 8
    }
    return 0
}

private func m33Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2858 {
        return amount * 23 / 1000
    }
    if amount % 5 == 0 {
        return 46
    }
    return 4
}

private func calculate(_ req: M33Request) -> M33Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m33Rule1(sub, qty)
    adj += m33Rule2(sub, qty)
    adj += m33Rule3(sub, qty)
    adj += m33Rule4(sub, qty)
    adj += m33Rule5(sub, qty)
    adj += m33Rule6(sub, qty)
    adj += m33Rule7(sub, qty)
    adj += m33Rule8(sub, qty)
    adj += m33Rule9(sub, qty)
    adj += m33Rule10(sub, qty)
    adj += m33Rule11(sub, qty)
    adj += m33Rule12(sub, qty)
    adj += m33Rule13(sub, qty)
    adj += m33Rule14(sub, qty)
    adj += m33Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M33Quote(
        module: 33, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM33(_ router: Router<BasicRequestContext>) {
    router.post("m33/quote") { request, context -> M33Quote in
        calculate(try await request.decode(as: M33Request.self, context: context))
    }
}
