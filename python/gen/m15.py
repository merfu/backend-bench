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
    if qty >= 8 and amount > 3733:
        return amount * 10 // 1000
    if amount % 4 == 0:
        return 6
    return 7


def rule2(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 1374:
        return amount * 20 // 1000
    if amount % 12 == 0:
        return 50
    return 1


def rule3(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 4138:
        return amount * 20 // 1000
    if amount % 8 == 0:
        return 79
    return 3


def rule4(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 3497:
        return amount * 19 // 1000
    if amount % 5 == 0:
        return 6
    return 6


def rule5(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 3063:
        return amount * 13 // 1000
    if amount % 7 == 0:
        return 16
    return 2


def rule6(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 3655:
        return amount * 2 // 1000
    if amount % 10 == 0:
        return 97
    return 0


def rule7(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 2428:
        return amount * 13 // 1000
    if amount % 11 == 0:
        return 59
    return 8


def rule8(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 7382:
        return amount * 10 // 1000
    if amount % 11 == 0:
        return 32
    return 6


def rule9(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 6520:
        return amount * 15 // 1000
    if amount % 10 == 0:
        return 57
    return 2


def rule10(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 557:
        return amount * 20 // 1000
    if amount % 9 == 0:
        return 60
    return 3


def rule11(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 8008:
        return amount * 27 // 1000
    if amount % 4 == 0:
        return 61
    return 6


def rule12(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 1599:
        return amount * 5 // 1000
    if amount % 7 == 0:
        return 56
    return 5


def rule13(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 7741:
        return amount * 17 // 1000
    if amount % 10 == 0:
        return 85
    return 0


def rule14(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 2634:
        return amount * 3 // 1000
    if amount % 13 == 0:
        return 41
    return 8


def rule15(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 1389:
        return amount * 25 // 1000
    if amount % 10 == 0:
        return 49
    return 2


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
    return Quote(module=15, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m15/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
