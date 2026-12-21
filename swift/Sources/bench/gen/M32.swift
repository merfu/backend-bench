import Hummingbird

struct M32Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M32Request: Codable {
    let customer: String
    let items: [M32Item]
}

struct M32Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m32Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 2585 {
        return amount * 14 / 1000
    }
    if amount % 3 == 0 {
        return 1
    }
    return 6
}

private func m32Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 2424 {
        return amount * 16 / 1000
    }
    if amount % 8 == 0 {
        return 74
    }
    return 2
}

private func m32Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 5076 {
        return amount * 28 / 1000
    }
    if amount % 11 == 0 {
        return 78
    }
    return 1
}

private func m32Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 7910 {
        return amount * 23 / 1000
    }
    if amount % 9 == 0 {
        return 37
    }
    return 5
}

private func m32Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6282 {
        return amount * 13 / 1000
    }
    if amount % 10 == 0 {
        return 72
    }
    return 9
}

private func m32Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 5775 {
        return amount * 1 / 1000
    }
    if amount % 13 == 0 {
        return 64
    }
    return 6
}

private func m32Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 5415 {
        return amount * 6 / 1000
    }
    if amount % 10 == 0 {
        return 39
    }
    return 2
}

private func m32Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 6676 {
        return amount * 19 / 1000
    }
    if amount % 5 == 0 {
        return 12
    }
    return 5
}

private func m32Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 4475 {
        return amount * 11 / 1000
    }
    if amount % 5 == 0 {
        return 55
    }
    return 0
}

private func m32Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 1277 {
        return amount * 9 / 1000
    }
    if amount % 11 == 0 {
        return 64
    }
    return 4
}

private func m32Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 5618 {
        return amount * 18 / 1000
    }
    if amount % 11 == 0 {
        return 56
    }
    return 8
}

private func m32Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 7546 {
        return amount * 13 / 1000
    }
    if amount % 9 == 0 {
        return 46
    }
    return 0
}

private func m32Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 7923 {
        return amount * 1 / 1000
    }
    if amount % 12 == 0 {
        return 9
    }
    return 8
}

private func m32Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 2121 {
        return amount * 14 / 1000
    }
    if amount % 7 == 0 {
        return 65
    }
    return 6
}

private func m32Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 9 && amount > 3026 {
        return amount * 29 / 1000
    }
    if amount % 5 == 0 {
        return 54
    }
    return 7
}

private func calculate(_ req: M32Request) -> M32Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m32Rule1(sub, qty)
    adj += m32Rule2(sub, qty)
    adj += m32Rule3(sub, qty)
    adj += m32Rule4(sub, qty)
    adj += m32Rule5(sub, qty)
    adj += m32Rule6(sub, qty)
    adj += m32Rule7(sub, qty)
    adj += m32Rule8(sub, qty)
    adj += m32Rule9(sub, qty)
    adj += m32Rule10(sub, qty)
    adj += m32Rule11(sub, qty)
    adj += m32Rule12(sub, qty)
    adj += m32Rule13(sub, qty)
    adj += m32Rule14(sub, qty)
    adj += m32Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M32Quote(
        module: 32, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM32(_ router: Router<BasicRequestContext>) {
    router.post("m32/quote") { request, context -> M32Quote in
        calculate(try await request.decode(as: M32Request.self, context: context))
    }
}
