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
    if qty >= 4 and amount > 4918:
        return amount * 18 // 1000
    if amount % 4 == 0:
        return 72
    return 7


def rule2(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 4435:
        return amount * 6 // 1000
    if amount % 7 == 0:
        return 46
    return 3


def rule3(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 6675:
        return amount * 21 // 1000
    if amount % 11 == 0:
        return 27
    return 4


def rule4(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 8771:
        return amount * 7 // 1000
    if amount % 5 == 0:
        return 58
    return 2


def rule5(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 7714:
        return amount * 19 // 1000
    if amount % 7 == 0:
        return 69
    return 3


def rule6(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 8859:
        return amount * 7 // 1000
    if amount % 4 == 0:
        return 97
    return 1


def rule7(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 1998:
        return amount * 18 // 1000
    if amount % 6 == 0:
        return 95
    return 6


def rule8(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 2876:
        return amount * 10 // 1000
    if amount % 2 == 0:
        return 50
    return 1


def rule9(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 4293:
        return amount * 11 // 1000
    if amount % 5 == 0:
        return 85
    return 1


def rule10(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 6422:
        return amount * 26 // 1000
    if amount % 10 == 0:
        return 98
    return 4


def rule11(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 1579:
        return amount * 23 // 1000
    if amount % 6 == 0:
        return 12
    return 3


def rule12(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2566:
        return amount * 27 // 1000
    if amount % 13 == 0:
        return 52
    return 4


def rule13(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 7108:
        return amount * 28 // 1000
    if amount % 9 == 0:
        return 81
    return 2


def rule14(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 3390:
        return amount * 1 // 1000
    if amount % 7 == 0:
        return 87
    return 5


def rule15(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 913:
        return amount * 22 // 1000
    if amount % 13 == 0:
        return 90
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
    return Quote(module=35, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m35/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
