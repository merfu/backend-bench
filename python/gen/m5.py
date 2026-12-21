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
    if qty >= 9 and amount > 1511:
        return amount * 11 // 1000
    if amount % 12 == 0:
        return 67
    return 8


def rule2(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 8405:
        return amount * 26 // 1000
    if amount % 3 == 0:
        return 72
    return 0


def rule3(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 3634:
        return amount * 9 // 1000
    if amount % 2 == 0:
        return 99
    return 1


def rule4(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 7908:
        return amount * 18 // 1000
    if amount % 2 == 0:
        return 98
    return 1


def rule5(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 5834:
        return amount * 20 // 1000
    if amount % 10 == 0:
        return 78
    return 8


def rule6(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 5041:
        return amount * 15 // 1000
    if amount % 10 == 0:
        return 69
    return 7


def rule7(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 4557:
        return amount * 23 // 1000
    if amount % 10 == 0:
        return 34
    return 8


def rule8(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 7832:
        return amount * 5 // 1000
    if amount % 8 == 0:
        return 16
    return 6


def rule9(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 5677:
        return amount * 3 // 1000
    if amount % 12 == 0:
        return 31
    return 6


def rule10(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 3984:
        return amount * 22 // 1000
    if amount % 6 == 0:
        return 16
    return 2


def rule11(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 2842:
        return amount * 9 // 1000
    if amount % 4 == 0:
        return 60
    return 3


def rule12(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 7025:
        return amount * 29 // 1000
    if amount % 9 == 0:
        return 21
    return 3


def rule13(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 7570:
        return amount * 17 // 1000
    if amount % 8 == 0:
        return 44
    return 6


def rule14(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6342:
        return amount * 11 // 1000
    if amount % 3 == 0:
        return 93
    return 5


def rule15(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 6037:
        return amount * 18 // 1000
    if amount % 9 == 0:
        return 57
    return 0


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
    return Quote(module=5, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m5/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
