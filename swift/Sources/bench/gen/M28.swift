import Hummingbird

struct M28Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M28Request: Codable {
    let customer: String
    let items: [M28Item]
}

struct M28Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m28Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 2839 {
        return amount * 11 / 1000
    }
    if amount % 5 == 0 {
        return 95
    }
    return 0
}

private func m28Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 7895 {
        return amount * 18 / 1000
    }
    if amount % 4 == 0 {
        return 57
    }
    return 2
}

private func m28Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7352 {
        return amount * 14 / 1000
    }
    if amount % 5 == 0 {
        return 20
    }
    return 0
}

private func m28Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 5358 {
        return amount * 11 / 1000
    }
    if amount % 4 == 0 {
        return 34
    }
    return 7
}

private func m28Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5711 {
        return amount * 15 / 1000
    }
    if amount % 9 == 0 {
        return 15
    }
    return 2
}

private func m28Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1431 {
        return amount * 21 / 1000
    }
    if amount % 12 == 0 {
        return 28
    }
    return 8
}

private func m28Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5189 {
        return amount * 4 / 1000
    }
    if amount % 6 == 0 {
        return 97
    }
    return 3
}

private func m28Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7578 {
        return amount * 9 / 1000
    }
    if amount % 5 == 0 {
        return 31
    }
    return 1
}

private func m28Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 5241 {
        return amount * 14 / 1000
    }
    if amount % 4 == 0 {
        return 8
    }
    return 4
}

private func m28Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 762 {
        return amount * 15 / 1000
    }
    if amount % 10 == 0 {
        return 44
    }
    return 8
}

private func m28Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 7758 {
        return amount * 1 / 1000
    }
    if amount % 10 == 0 {
        return 37
    }
    return 2
}

private func m28Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7631 {
        return amount * 2 / 1000
    }
    if amount % 8 == 0 {
        return 28
    }
    return 4
}

private func m28Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 2762 {
        return amount * 27 / 1000
    }
    if amount % 4 == 0 {
        return 67
    }
    return 3
}

private func m28Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 3722 {
        return amount * 20 / 1000
    }
    if amount % 3 == 0 {
        return 12
    }
    return 9
}

private func m28Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4987 {
        return amount * 6 / 1000
    }
    if amount % 5 == 0 {
        return 18
    }
    return 9
}

private func calculate(_ req: M28Request) -> M28Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m28Rule1(sub, qty)
    adj += m28Rule2(sub, qty)
    adj += m28Rule3(sub, qty)
    adj += m28Rule4(sub, qty)
    adj += m28Rule5(sub, qty)
    adj += m28Rule6(sub, qty)
    adj += m28Rule7(sub, qty)
    adj += m28Rule8(sub, qty)
    adj += m28Rule9(sub, qty)
    adj += m28Rule10(sub, qty)
    adj += m28Rule11(sub, qty)
    adj += m28Rule12(sub, qty)
    adj += m28Rule13(sub, qty)
    adj += m28Rule14(sub, qty)
    adj += m28Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M28Quote(
        module: 28, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM28(_ router: Router<BasicRequestContext>) {
    router.post("m28/quote") { request, context -> M28Quote in
        calculate(try await request.decode(as: M28Request.self, context: context))
    }
}
