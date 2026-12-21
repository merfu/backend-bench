import Hummingbird

struct M24Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M24Request: Codable {
    let customer: String
    let items: [M24Item]
}

struct M24Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m24Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 1934 {
        return amount * 26 / 1000
    }
    if amount % 2 == 0 {
        return 52
    }
    return 8
}

private func m24Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1314 {
        return amount * 13 / 1000
    }
    if amount % 6 == 0 {
        return 14
    }
    return 0
}

private func m24Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3611 {
        return amount * 27 / 1000
    }
    if amount % 9 == 0 {
        return 78
    }
    return 0
}

private func m24Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 6661 {
        return amount * 20 / 1000
    }
    if amount % 4 == 0 {
        return 81
    }
    return 9
}

private func m24Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 3981 {
        return amount * 2 / 1000
    }
    if amount % 12 == 0 {
        return 82
    }
    return 7
}

private func m24Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2160 {
        return amount * 22 / 1000
    }
    if amount % 4 == 0 {
        return 5
    }
    return 6
}

private func m24Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 719 {
        return amount * 12 / 1000
    }
    if amount % 4 == 0 {
        return 40
    }
    return 8
}

private func m24Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5448 {
        return amount * 6 / 1000
    }
    if amount % 8 == 0 {
        return 5
    }
    return 5
}

private func m24Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7556 {
        return amount * 19 / 1000
    }
    if amount % 12 == 0 {
        return 75
    }
    return 0
}

private func m24Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1145 {
        return amount * 27 / 1000
    }
    if amount % 3 == 0 {
        return 54
    }
    return 9
}

private func m24Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 7814 {
        return amount * 3 / 1000
    }
    if amount % 2 == 0 {
        return 88
    }
    return 6
}

private func m24Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8289 {
        return amount * 25 / 1000
    }
    if amount % 8 == 0 {
        return 71
    }
    return 1
}

private func m24Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 8236 {
        return amount * 7 / 1000
    }
    if amount % 4 == 0 {
        return 81
    }
    return 0
}

private func m24Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 578 {
        return amount * 1 / 1000
    }
    if amount % 12 == 0 {
        return 86
    }
    return 1
}

private func m24Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 4075 {
        return amount * 28 / 1000
    }
    if amount % 3 == 0 {
        return 17
    }
    return 7
}

private func calculate(_ req: M24Request) -> M24Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m24Rule1(sub, qty)
    adj += m24Rule2(sub, qty)
    adj += m24Rule3(sub, qty)
    adj += m24Rule4(sub, qty)
    adj += m24Rule5(sub, qty)
    adj += m24Rule6(sub, qty)
    adj += m24Rule7(sub, qty)
    adj += m24Rule8(sub, qty)
    adj += m24Rule9(sub, qty)
    adj += m24Rule10(sub, qty)
    adj += m24Rule11(sub, qty)
    adj += m24Rule12(sub, qty)
    adj += m24Rule13(sub, qty)
    adj += m24Rule14(sub, qty)
    adj += m24Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M24Quote(
        module: 24, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM24(_ router: Router<BasicRequestContext>) {
    router.post("m24/quote") { request, context -> M24Quote in
        calculate(try await request.decode(as: M24Request.self, context: context))
    }
}
