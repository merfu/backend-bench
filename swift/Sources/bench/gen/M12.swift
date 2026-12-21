import Hummingbird

struct M12Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M12Request: Codable {
    let customer: String
    let items: [M12Item]
}

struct M12Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m12Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 1800 {
        return amount * 30 / 1000
    }
    if amount % 4 == 0 {
        return 43
    }
    return 3
}

private func m12Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8161 {
        return amount * 2 / 1000
    }
    if amount % 6 == 0 {
        return 86
    }
    return 6
}

private func m12Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 5934 {
        return amount * 15 / 1000
    }
    if amount % 4 == 0 {
        return 14
    }
    return 0
}

private func m12Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 5084 {
        return amount * 3 / 1000
    }
    if amount % 7 == 0 {
        return 54
    }
    return 1
}

private func m12Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3898 {
        return amount * 13 / 1000
    }
    if amount % 7 == 0 {
        return 99
    }
    return 4
}

private func m12Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 1937 {
        return amount * 2 / 1000
    }
    if amount % 13 == 0 {
        return 61
    }
    return 3
}

private func m12Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7812 {
        return amount * 7 / 1000
    }
    if amount % 7 == 0 {
        return 47
    }
    return 7
}

private func m12Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 7230 {
        return amount * 8 / 1000
    }
    if amount % 12 == 0 {
        return 99
    }
    return 6
}

private func m12Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 6653 {
        return amount * 2 / 1000
    }
    if amount % 9 == 0 {
        return 9
    }
    return 0
}

private func m12Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 3693 {
        return amount * 24 / 1000
    }
    if amount % 3 == 0 {
        return 78
    }
    return 5
}

private func m12Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 4961 {
        return amount * 11 / 1000
    }
    if amount % 11 == 0 {
        return 6
    }
    return 4
}

private func m12Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 5015 {
        return amount * 10 / 1000
    }
    if amount % 2 == 0 {
        return 93
    }
    return 9
}

private func m12Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 2 && amount > 897 {
        return amount * 27 / 1000
    }
    if amount % 5 == 0 {
        return 14
    }
    return 7
}

private func m12Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 6832 {
        return amount * 26 / 1000
    }
    if amount % 6 == 0 {
        return 56
    }
    return 7
}

private func m12Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 8635 {
        return amount * 6 / 1000
    }
    if amount % 2 == 0 {
        return 95
    }
    return 4
}

private func calculate(_ req: M12Request) -> M12Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m12Rule1(sub, qty)
    adj += m12Rule2(sub, qty)
    adj += m12Rule3(sub, qty)
    adj += m12Rule4(sub, qty)
    adj += m12Rule5(sub, qty)
    adj += m12Rule6(sub, qty)
    adj += m12Rule7(sub, qty)
    adj += m12Rule8(sub, qty)
    adj += m12Rule9(sub, qty)
    adj += m12Rule10(sub, qty)
    adj += m12Rule11(sub, qty)
    adj += m12Rule12(sub, qty)
    adj += m12Rule13(sub, qty)
    adj += m12Rule14(sub, qty)
    adj += m12Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M12Quote(
        module: 12, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM12(_ router: Router<BasicRequestContext>) {
    router.post("m12/quote") { request, context -> M12Quote in
        calculate(try await request.decode(as: M12Request.self, context: context))
    }
}
