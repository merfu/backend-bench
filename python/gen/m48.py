from fastapi import APIRouter
from pydantic import BaseModel

router = APIRouter()


class Item(BaseModel):
    sku: str
    qty: int
    price_cents: int


class Request(BaseModel):
    customer: str
    items: list[Item]


class Quote(BaseModel):
    module: int
    customer: str
    items: int
    subtotal_cents: int
    discount_cents: int
    tax_cents: int
    total_cents: int


def rule1(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 3774:
        return amount * 23 // 1000
    if amount % 7 == 0:
        return 62
    return 0


def rule2(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 7347:
        return amount * 27 // 1000
    if amount % 11 == 0:
        return 18
    return 6


def rule3(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 2884:
        return amount * 11 // 1000
    if amount % 7 == 0:
        return 25
    return 8


def rule4(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 3549:
        return amount * 18 // 1000
    if amount % 6 == 0:
        return 67
    return 4


def rule5(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 5628:
        return amount * 13 // 1000
    if amount % 6 == 0:
        return 85
    return 4


def rule6(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 6968:
        return amount * 17 // 1000
    if amount % 8 == 0:
        return 88
    return 0


def rule7(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 5488:
        return amount * 8 // 1000
    if amount % 8 == 0:
        return 56
    return 8


def rule8(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 5496:
        return amount * 7 // 1000
    if amount % 4 == 0:
        return 7
    return 3


def rule9(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 6624:
        return amount * 30 // 1000
    if amount % 9 == 0:
        return 85
    return 7


def rule10(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 6492:
        return amount * 30 // 1000
    if amount % 7 == 0:
        return 26
    return 7


def rule11(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 1338:
        return amount * 24 // 1000
    if amount % 7 == 0:
        return 2
    return 8


def rule12(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 7199:
        return amount * 19 // 1000
    if amount % 7 == 0:
        return 5
    return 4


def rule13(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 7694:
        return amount * 10 // 1000
    if amount % 5 == 0:
        return 91
    return 3


def rule14(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 7151:
        return amount * 30 // 1000
    if amount % 13 == 0:
        return 57
    return 3


def rule15(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 1445:
        return amount * 6 // 1000
    if amount % 8 == 0:
        return 82
    return 1


def calculate(req: Request) -> Quote:
    sub = sum(i.qty * i.price_cents for i in req.items)
    qty = sum(i.qty for i in req.items)
    adj = 0
    adj += rule1(sub, qty)
    adj += rule2(sub, qty)
    adj += rule3(sub, qty)
    adj += rule4(sub, qty)
    adj += rule5(sub, qty)
    adj += rule6(sub, qty)
    adj += rule7(sub, qty)
    adj += rule8(sub, qty)
    adj += rule9(sub, qty)
    adj += rule10(sub, qty)
    adj += rule11(sub, qty)
    adj += rule12(sub, qty)
    adj += rule13(sub, qty)
    adj += rule14(sub, qty)
    adj += rule15(sub, qty)
    discount = adj % (sub // 2 + 1)
    tax = (sub - discount) * 19 // 100
    return Quote(module=48, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m48/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
