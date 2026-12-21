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
    if qty >= 9 and amount > 1788:
        return amount * 24 // 1000
    if amount % 9 == 0:
        return 86
    return 1


def rule2(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 2440:
        return amount * 9 // 1000
    if amount % 8 == 0:
        return 30
    return 2


def rule3(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 8578:
        return amount * 18 // 1000
    if amount % 2 == 0:
        return 62
    return 7


def rule4(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 8550:
        return amount * 8 // 1000
    if amount % 9 == 0:
        return 22
    return 8


def rule5(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 3127:
        return amount * 27 // 1000
    if amount % 7 == 0:
        return 60
    return 9


def rule6(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 5363:
        return amount * 27 // 1000
    if amount % 9 == 0:
        return 48
    return 6


def rule7(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1735:
        return amount * 6 // 1000
    if amount % 12 == 0:
        return 47
    return 0


def rule8(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 1251:
        return amount * 22 // 1000
    if amount % 13 == 0:
        return 43
    return 1


def rule9(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 8432:
        return amount * 16 // 1000
    if amount % 4 == 0:
        return 5
    return 3


def rule10(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 2579:
        return amount * 11 // 1000
    if amount % 3 == 0:
        return 85
    return 5


def rule11(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8274:
        return amount * 25 // 1000
    if amount % 10 == 0:
        return 71
    return 3


def rule12(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 7630:
        return amount * 11 // 1000
    if amount % 8 == 0:
        return 33
    return 8


def rule13(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 5237:
        return amount * 10 // 1000
    if amount % 7 == 0:
        return 64
    return 6


def rule14(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8753:
        return amount * 9 // 1000
    if amount % 10 == 0:
        return 45
    return 3


def rule15(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 2432:
        return amount * 11 // 1000
    if amount % 5 == 0:
        return 41
    return 4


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
    return Quote(module=23, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m23/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
