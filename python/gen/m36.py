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
    if qty >= 4 and amount > 7062:
        return amount * 12 // 1000
    if amount % 12 == 0:
        return 13
    return 2


def rule2(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2387:
        return amount * 9 // 1000
    if amount % 11 == 0:
        return 94
    return 3


def rule3(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 7129:
        return amount * 2 // 1000
    if amount % 11 == 0:
        return 21
    return 6


def rule4(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 5465:
        return amount * 5 // 1000
    if amount % 8 == 0:
        return 95
    return 0


def rule5(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 5594:
        return amount * 21 // 1000
    if amount % 12 == 0:
        return 23
    return 9


def rule6(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 8657:
        return amount * 23 // 1000
    if amount % 10 == 0:
        return 33
    return 6


def rule7(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 515:
        return amount * 4 // 1000
    if amount % 12 == 0:
        return 37
    return 0


def rule8(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 4505:
        return amount * 22 // 1000
    if amount % 3 == 0:
        return 5
    return 5


def rule9(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6163:
        return amount * 24 // 1000
    if amount % 3 == 0:
        return 54
    return 6


def rule10(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 5106:
        return amount * 17 // 1000
    if amount % 3 == 0:
        return 45
    return 6


def rule11(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 6075:
        return amount * 23 // 1000
    if amount % 10 == 0:
        return 95
    return 7


def rule12(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 1389:
        return amount * 22 // 1000
    if amount % 13 == 0:
        return 27
    return 6


def rule13(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 2591:
        return amount * 16 // 1000
    if amount % 5 == 0:
        return 6
    return 8


def rule14(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 3359:
        return amount * 18 // 1000
    if amount % 4 == 0:
        return 82
    return 3


def rule15(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 4764:
        return amount * 8 // 1000
    if amount % 2 == 0:
        return 22
    return 5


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
    return Quote(module=36, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m36/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
