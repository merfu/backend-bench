import Hummingbird

struct M14Item: Codable {
    let sku: String
    let qty: Int
    let price_cents: Int
}

struct M14Request: Codable {
    let customer: String
    let items: [M14Item]
}

struct M14Quote: ResponseCodable {
    let module: Int
    let customer: String
    let items: Int
    let subtotal_cents: Int
    let discount_cents: Int
    let tax_cents: Int
    let total_cents: Int
}

private func m14Rule1(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 603 {
        return amount * 4 / 1000
    }
    if amount % 12 == 0 {
        return 77
    }
    return 9
}

private func m14Rule2(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 4065 {
        return amount * 2 / 1000
    }
    if amount % 7 == 0 {
        return 44
    }
    return 2
}

private func m14Rule3(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 3841 {
        return amount * 9 / 1000
    }
    if amount % 2 == 0 {
        return 77
    }
    return 3
}

private func m14Rule4(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 5861 {
        return amount * 14 / 1000
    }
    if amount % 12 == 0 {
        return 48
    }
    return 2
}

private func m14Rule5(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 1776 {
        return amount * 7 / 1000
    }
    if amount % 2 == 0 {
        return 64
    }
    return 8
}

private func m14Rule6(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 8 && amount > 1536 {
        return amount * 14 / 1000
    }
    if amount % 3 == 0 {
        return 51
    }
    return 8
}

private func m14Rule7(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 1993 {
        return amount * 21 / 1000
    }
    if amount % 4 == 0 {
        return 51
    }
    return 4
}

private func m14Rule8(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 5141 {
        return amount * 22 / 1000
    }
    if amount % 6 == 0 {
        return 54
    }
    return 0
}

private func m14Rule9(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 5 && amount > 6352 {
        return amount * 14 / 1000
    }
    if amount % 8 == 0 {
        return 3
    }
    return 5
}

private func m14Rule10(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 4 && amount > 6901 {
        return amount * 24 / 1000
    }
    if amount % 8 == 0 {
        return 27
    }
    return 0
}

private func m14Rule11(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 7 && amount > 3065 {
        return amount * 14 / 1000
    }
    if amount % 3 == 0 {
        return 12
    }
    return 6
}

private func m14Rule12(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8051 {
        return amount * 25 / 1000
    }
    if amount % 4 == 0 {
        return 17
    }
    return 0
}

private func m14Rule13(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 1 && amount > 2834 {
        return amount * 21 / 1000
    }
    if amount % 8 == 0 {
        return 12
    }
    return 9
}

private func m14Rule14(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 6 && amount > 8765 {
        return amount * 6 / 1000
    }
    if amount % 4 == 0 {
        return 45
    }
    return 4
}

private func m14Rule15(_ amount: Int, _ qty: Int) -> Int {
    if qty >= 3 && amount > 3314 {
        return amount * 30 / 1000
    }
    if amount % 3 == 0 {
        return 14
    }
    return 6
}

private func calculate(_ req: M14Request) -> M14Quote {
    let sub = req.items.reduce(0) { $0 + $1.qty * $1.price_cents }
    let qty = req.items.reduce(0) { $0 + $1.qty }
    var adj = 0
    adj += m14Rule1(sub, qty)
    adj += m14Rule2(sub, qty)
    adj += m14Rule3(sub, qty)
    adj += m14Rule4(sub, qty)
    adj += m14Rule5(sub, qty)
    adj += m14Rule6(sub, qty)
    adj += m14Rule7(sub, qty)
    adj += m14Rule8(sub, qty)
    adj += m14Rule9(sub, qty)
    adj += m14Rule10(sub, qty)
    adj += m14Rule11(sub, qty)
    adj += m14Rule12(sub, qty)
    adj += m14Rule13(sub, qty)
    adj += m14Rule14(sub, qty)
    adj += m14Rule15(sub, qty)
    let discount = adj % (sub / 2 + 1)
    let tax = (sub - discount) * 19 / 100
    return M14Quote(
        module: 14, customer: req.customer, items: req.items.count, subtotal_cents: sub,
        discount_cents: discount, tax_cents: tax, total_cents: sub - discount + tax)
}

func registerM14(_ router: Router<BasicRequestContext>) {
    router.post("m14/quote") { request, context -> M14Quote in
        calculate(try await request.decode(as: M14Request.self, context: context))
    }
}
