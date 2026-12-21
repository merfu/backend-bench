import Hummingbird

struct M40Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M40Request: Codable {
    let customer: String
    let items: [M40Item]
}

struct M40Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m40Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 8031 {
        return amount * 10 / 1000
    }
    if amount % 3 == 0 {
        return 91
    }
    return 2
}

private func m40Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1936 {
        return amount * 20 / 1000
    }
    if amount % 5 == 0 {
        return 73
    }
    return 1
}

private func m40Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 3252 {
        return amount * 12 / 1000
    }
    if amount % 13 == 0 {
        return 44
    }
    return 0
}

private func m40Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2510 {
        return amount * 8 / 1000
    }
    if amount % 7 == 0 {
        return 66
    }
    return 8
}

private func m40Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8511 {
        return amount * 2 / 1000
    }
    if amount % 11 == 0 {
        return 46
    }
    return 1
}

private func m40Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 5863 {
        return amount * 26 / 1000
    }
    if amount % 11 == 0 {
        return 15
    }
    return 0
}

private func m40Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 4671 {
        return amount * 12 / 1000
    }
    if amount % 5 == 0 {
        return 89
    }
    return 7
}

private func m40Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7706 {
        return amount * 4 / 1000
    }
    if amount % 2 == 0 {
        return 63
    }
    return 1
}

private func m40Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 4733 {
        return amount * 6 / 1000
    }
    if amount % 4 == 0 {
        return 71
    }
    return 4
}

private func m40Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 2863 {
        return amount * 19 / 1000
    }
    if amount % 6 == 0 {
        return 69
    }
    return 4
}

private func m40Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 726 {
        return amount * 1 / 1000
    }
    if amount % 7 == 0 {
        return 20
    }
    return 7
}

private func m40Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 8429 {
        return amount * 28 / 1000
    }
    if amount % 2 == 0 {
        return 5
    }
    return 1
}

private func m40Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 6931 {
        return amount * 27 / 1000
    }
    if amount % 9 == 0 {
        return 21
    }
    return 7
}

private func m40Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 4255 {
        return amount * 28 / 1000
    }
    if amount % 11 == 0 {
        return 67
    }
    return 1
}

private func m40Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 5894 {
        return amount * 17 / 1000
    }
    if amount % 5 == 0 {
        return 40
    }
    return 2
}

private func calculate(_ req: M40Request) -> M40Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m40Rule1(sub, qty)
    adj += m40Rule2(sub, qty)
    adj += m40Rule3(sub, qty)
    adj += m40Rule4(sub, qty)
    adj += m40Rule5(sub, qty)
    adj += m40Rule6(sub, qty)
    adj += m40Rule7(sub, qty)
    adj += m40Rule8(sub, qty)
    adj += m40Rule9(sub, qty)
    adj += m40Rule10(sub, qty)
    adj += m40Rule11(sub, qty)
    adj += m40Rule12(sub, qty)
    adj += m40Rule13(sub, qty)
    adj += m40Rule14(sub, qty)
    adj += m40Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M40Quote(
        module: 40, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM40(_ router: Router<BasicRequestContext>) {
    router.post("m40/quote") { request, context -> M40Quote in
        calculate(try await request.decode(as: M40Request.self, context: context))
    }
}
