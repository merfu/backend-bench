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
    if qty >= 3 and amount > 4201:
        return amount * 4 // 1000
    if amount % 6 == 0:
        return 30
    return 0


def rule2(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 5997:
        return amount * 29 // 1000
    if amount % 13 == 0:
        return 89
    return 4


def rule3(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 4857:
        return amount * 21 // 1000
    if amount % 10 == 0:
        return 87
    return 6


def rule4(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 4846:
        return amount * 10 // 1000
    if amount % 12 == 0:
        return 28
    return 1


def rule5(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 749:
        return amount * 6 // 1000
    if amount % 6 == 0:
        return 31
    return 3


def rule6(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 5855:
        return amount * 7 // 1000
    if amount % 8 == 0:
        return 43
    return 9


def rule7(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6716:
        return amount * 30 // 1000
    if amount % 12 == 0:
        return 89
    return 8


def rule8(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 8235:
        return amount * 27 // 1000
    if amount % 10 == 0:
        return 90
    return 0


def rule9(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 7663:
        return amount * 24 // 1000
    if amount % 5 == 0:
        return 74
    return 4


def rule10(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6915:
        return amount * 20 // 1000
    if amount % 11 == 0:
        return 10
    return 9


def rule11(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 2869:
        return amount * 2 // 1000
    if amount % 2 == 0:
        return 15
    return 1


def rule12(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 6150:
        return amount * 5 // 1000
    if amount % 13 == 0:
        return 4
    return 0


def rule13(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 2767:
        return amount * 23 // 1000
    if amount % 12 == 0:
        return 82
    return 0


def rule14(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 1264:
        return amount * 3 // 1000
    if amount % 11 == 0:
        return 98
    return 5


def rule15(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 1580:
        return amount * 29 // 1000
    if amount % 13 == 0:
        return 50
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
    return Quote(module=18, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m18/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
