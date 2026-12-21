import Hummingbird

struct M34Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M34Request: Codable {
    let customer: String
    let items: [M34Item]
}

struct M34Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m34Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 1038 {
        return amount * 9 / 1000
    }
    if amount % 12 == 0 {
        return 13
    }
    return 9
}

private func m34Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6216 {
        return amount * 7 / 1000
    }
    if amount % 9 == 0 {
        return 80
    }
    return 6
}

private func m34Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1395 {
        return amount * 8 / 1000
    }
    if amount % 8 == 0 {
        return 75
    }
    return 0
}

private func m34Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1394 {
        return amount * 20 / 1000
    }
    if amount % 5 == 0 {
        return 32
    }
    return 3
}

private func m34Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3111 {
        return amount * 30 / 1000
    }
    if amount % 11 == 0 {
        return 23
    }
    return 5
}

private func m34Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7961 {
        return amount * 10 / 1000
    }
    if amount % 8 == 0 {
        return 78
    }
    return 4
}

private func m34Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1606 {
        return amount * 8 / 1000
    }
    if amount % 12 == 0 {
        return 50
    }
    return 9
}

private func m34Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7274 {
        return amount * 10 / 1000
    }
    if amount % 8 == 0 {
        return 92
    }
    return 7
}

private func m34Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 4487 {
        return amount * 3 / 1000
    }
    if amount % 4 == 0 {
        return 22
    }
    return 5
}

private func m34Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 3556 {
        return amount * 1 / 1000
    }
    if amount % 6 == 0 {
        return 51
    }
    return 8
}

private func m34Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2382 {
        return amount * 11 / 1000
    }
    if amount % 10 == 0 {
        return 50
    }
    return 5
}

private func m34Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1572 {
        return amount * 4 / 1000
    }
    if amount % 8 == 0 {
        return 45
    }
    return 8
}

private func m34Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6846 {
        return amount * 7 / 1000
    }
    if amount % 9 == 0 {
        return 37
    }
    return 5
}

private func m34Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 7636 {
        return amount * 2 / 1000
    }
    if amount % 6 == 0 {
        return 86
    }
    return 0
}

private func m34Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 3054 {
        return amount * 8 / 1000
    }
    if amount % 13 == 0 {
        return 17
    }
    return 1
}

private func calculate(_ req: M34Request) -> M34Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m34Rule1(sub, qty)
    adj += m34Rule2(sub, qty)
    adj += m34Rule3(sub, qty)
    adj += m34Rule4(sub, qty)
    adj += m34Rule5(sub, qty)
    adj += m34Rule6(sub, qty)
    adj += m34Rule7(sub, qty)
    adj += m34Rule8(sub, qty)
    adj += m34Rule9(sub, qty)
    adj += m34Rule10(sub, qty)
    adj += m34Rule11(sub, qty)
    adj += m34Rule12(sub, qty)
    adj += m34Rule13(sub, qty)
    adj += m34Rule14(sub, qty)
    adj += m34Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M34Quote(
        module: 34, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM34(_ router: Router<BasicRequestContext>) {
    router.post("m34/quote") { request, context -> M34Quote in
        calculate(try await request.decode(as: M34Request.self, context: context))
    }
}
