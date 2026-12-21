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
    if qty >= 1 and amount > 8917:
        return amount * 29 // 1000
    if amount % 6 == 0:
        return 11
    return 7


def rule2(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 2931:
        return amount * 15 // 1000
    if amount % 3 == 0:
        return 66
    return 2


def rule3(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 7160:
        return amount * 19 // 1000
    if amount % 6 == 0:
        return 36
    return 3


def rule4(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 5204:
        return amount * 27 // 1000
    if amount % 9 == 0:
        return 79
    return 9


def rule5(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6834:
        return amount * 7 // 1000
    if amount % 10 == 0:
        return 91
    return 5


def rule6(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 5475:
        return amount * 20 // 1000
    if amount % 9 == 0:
        return 61
    return 4


def rule7(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 4469:
        return amount * 11 // 1000
    if amount % 5 == 0:
        return 25
    return 8


def rule8(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 6777:
        return amount * 19 // 1000
    if amount % 8 == 0:
        return 2
    return 5


def rule9(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 4408:
        return amount * 11 // 1000
    if amount % 10 == 0:
        return 42
    return 7


def rule10(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 5166:
        return amount * 29 // 1000
    if amount % 5 == 0:
        return 38
    return 0


def rule11(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 3097:
        return amount * 18 // 1000
    if amount % 3 == 0:
        return 78
    return 5


def rule12(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 1516:
        return amount * 17 // 1000
    if amount % 8 == 0:
        return 57
    return 5


def rule13(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 4189:
        return amount * 22 // 1000
    if amount % 13 == 0:
        return 20
    return 6


def rule14(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 6274:
        return amount * 5 // 1000
    if amount % 12 == 0:
        return 26
    return 9


def rule15(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 8983:
        return amount * 4 // 1000
    if amount % 13 == 0:
        return 96
    return 7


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
    return Quote(module=31, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m31/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
