import Hummingbird

struct M35Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M35Request: Codable {
    let customer: String
    let items: [M35Item]
}

struct M35Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m35Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4918 {
        return amount * 18 / 1000
    }
    if amount % 4 == 0 {
        return 72
    }
    return 7
}

private func m35Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 4435 {
        return amount * 6 / 1000
    }
    if amount % 7 == 0 {
        return 46
    }
    return 3
}

private func m35Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 6675 {
        return amount * 21 / 1000
    }
    if amount % 11 == 0 {
        return 27
    }
    return 4
}

private func m35Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 8771 {
        return amount * 7 / 1000
    }
    if amount % 5 == 0 {
        return 58
    }
    return 2
}

private func m35Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 7714 {
        return amount * 19 / 1000
    }
    if amount % 7 == 0 {
        return 69
    }
    return 3
}

private func m35Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 8859 {
        return amount * 7 / 1000
    }
    if amount % 4 == 0 {
        return 97
    }
    return 1
}

private func m35Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 1998 {
        return amount * 18 / 1000
    }
    if amount % 6 == 0 {
        return 95
    }
    return 6
}

private func m35Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2876 {
        return amount * 10 / 1000
    }
    if amount % 2 == 0 {
        return 50
    }
    return 1
}

private func m35Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 4293 {
        return amount * 11 / 1000
    }
    if amount % 5 == 0 {
        return 85
    }
    return 1
}

private func m35Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 6422 {
        return amount * 26 / 1000
    }
    if amount % 10 == 0 {
        return 98
    }
    return 4
}

private func m35Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 1579 {
        return amount * 23 / 1000
    }
    if amount % 6 == 0 {
        return 12
    }
    return 3
}

private func m35Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2566 {
        return amount * 27 / 1000
    }
    if amount % 13 == 0 {
        return 52
    }
    return 4
}

private func m35Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7108 {
        return amount * 28 / 1000
    }
    if amount % 9 == 0 {
        return 81
    }
    return 2
}

private func m35Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 3390 {
        return amount * 1 / 1000
    }
    if amount % 7 == 0 {
        return 87
    }
    return 5
}

private func m35Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 913 {
        return amount * 22 / 1000
    }
    if amount % 13 == 0 {
        return 90
    }
    return 7
}

private func calculate(_ req: M35Request) -> M35Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m35Rule1(sub, qty)
    adj += m35Rule2(sub, qty)
    adj += m35Rule3(sub, qty)
    adj += m35Rule4(sub, qty)
    adj += m35Rule5(sub, qty)
    adj += m35Rule6(sub, qty)
    adj += m35Rule7(sub, qty)
    adj += m35Rule8(sub, qty)
    adj += m35Rule9(sub, qty)
    adj += m35Rule10(sub, qty)
    adj += m35Rule11(sub, qty)
    adj += m35Rule12(sub, qty)
    adj += m35Rule13(sub, qty)
    adj += m35Rule14(sub, qty)
    adj += m35Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M35Quote(
        module: 35, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM35(_ router: Router<BasicRequestContext>) {
    router.post("m35/quote") { request, context -> M35Quote in
        calculate(try await request.decode(as: M35Request.self, context: context))
    }
}
