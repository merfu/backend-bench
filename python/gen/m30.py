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
    if qty >= 8 and amount > 8704:
        return amount * 25 // 1000
    if amount % 6 == 0:
        return 15
    return 1


def rule2(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 7146:
        return amount * 29 // 1000
    if amount % 4 == 0:
        return 70
    return 9


def rule3(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 4219:
        return amount * 5 // 1000
    if amount % 12 == 0:
        return 74
    return 7


def rule4(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 3192:
        return amount * 27 // 1000
    if amount % 2 == 0:
        return 82
    return 6


def rule5(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1093:
        return amount * 13 // 1000
    if amount % 2 == 0:
        return 47
    return 5


def rule6(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 4438:
        return amount * 27 // 1000
    if amount % 7 == 0:
        return 92
    return 6


def rule7(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 7063:
        return amount * 28 // 1000
    if amount % 10 == 0:
        return 7
    return 5


def rule8(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 2902:
        return amount * 22 // 1000
    if amount % 7 == 0:
        return 32
    return 6


def rule9(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 6470:
        return amount * 4 // 1000
    if amount % 10 == 0:
        return 24
    return 1


def rule10(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 7594:
        return amount * 7 // 1000
    if amount % 10 == 0:
        return 86
    return 0


def rule11(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 2784:
        return amount * 14 // 1000
    if amount % 8 == 0:
        return 59
    return 0


def rule12(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 1063:
        return amount * 28 // 1000
    if amount % 12 == 0:
        return 80
    return 4


def rule13(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 1086:
        return amount * 20 // 1000
    if amount % 3 == 0:
        return 33
    return 1


def rule14(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 723:
        return amount * 14 // 1000
    if amount % 5 == 0:
        return 6
    return 4


def rule15(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 5503:
        return amount * 12 // 1000
    if amount % 12 == 0:
        return 22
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
    return Quote(module=30, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m30/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
