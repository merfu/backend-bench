import Hummingbird

struct M37Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M37Request: Codable {
    let customer: String
    let items: [M37Item]
}

struct M37Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m37Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7244 {
        return amount * 3 / 1000
    }
    if amount % 5 == 0 {
        return 82
    }
    return 4
}

private func m37Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2737 {
        return amount * 22 / 1000
    }
    if amount % 13 == 0 {
        return 63
    }
    return 7
}

private func m37Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4460 {
        return amount * 1 / 1000
    }
    if amount % 10 == 0 {
        return 89
    }
    return 7
}

private func m37Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 6258 {
        return amount * 23 / 1000
    }
    if amount % 6 == 0 {
        return 18
    }
    return 2
}

private func m37Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5965 {
        return amount * 21 / 1000
    }
    if amount % 3 == 0 {
        return 71
    }
    return 6
}

private func m37Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 3036 {
        return amount * 20 / 1000
    }
    if amount % 9 == 0 {
        return 99
    }
    return 6
}

private func m37Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2375 {
        return amount * 23 / 1000
    }
    if amount % 6 == 0 {
        return 2
    }
    return 5
}

private func m37Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 3882 {
        return amount * 2 / 1000
    }
    if amount % 2 == 0 {
        return 36
    }
    return 4
}

private func m37Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2311 {
        return amount * 23 / 1000
    }
    if amount % 6 == 0 {
        return 58
    }
    return 1
}

private func m37Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 5816 {
        return amount * 15 / 1000
    }
    if amount % 9 == 0 {
        return 73
    }
    return 5
}

private func m37Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 3254 {
        return amount * 18 / 1000
    }
    if amount % 3 == 0 {
        return 6
    }
    return 0
}

private func m37Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8454 {
        return amount * 3 / 1000
    }
    if amount % 13 == 0 {
        return 92
    }
    return 5
}

private func m37Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2282 {
        return amount * 21 / 1000
    }
    if amount % 9 == 0 {
        return 56
    }
    return 7
}

private func m37Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 5772 {
        return amount * 1 / 1000
    }
    if amount % 7 == 0 {
        return 12
    }
    return 4
}

private func m37Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 4530 {
        return amount * 3 / 1000
    }
    if amount % 4 == 0 {
        return 96
    }
    return 0
}

private func calculate(_ req: M37Request) -> M37Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m37Rule1(sub, qty)
    adj += m37Rule2(sub, qty)
    adj += m37Rule3(sub, qty)
    adj += m37Rule4(sub, qty)
    adj += m37Rule5(sub, qty)
    adj += m37Rule6(sub, qty)
    adj += m37Rule7(sub, qty)
    adj += m37Rule8(sub, qty)
    adj += m37Rule9(sub, qty)
    adj += m37Rule10(sub, qty)
    adj += m37Rule11(sub, qty)
    adj += m37Rule12(sub, qty)
    adj += m37Rule13(sub, qty)
    adj += m37Rule14(sub, qty)
    adj += m37Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M37Quote(
        module: 37, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM37(_ router: Router<BasicRequestContext>) {
    router.post("m37/quote") { request, context -> M37Quote in
        calculate(try await request.decode(as: M37Request.self, context: context))
    }
}
