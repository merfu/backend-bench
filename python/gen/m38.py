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
    if qty >= 1 and amount > 6976:
        return amount * 27 // 1000
    if amount % 4 == 0:
        return 38
    return 5


def rule2(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 3260:
        return amount * 4 // 1000
    if amount % 13 == 0:
        return 40
    return 9


def rule3(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 6715:
        return amount * 6 // 1000
    if amount % 12 == 0:
        return 46
    return 5


def rule4(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6537:
        return amount * 5 // 1000
    if amount % 10 == 0:
        return 48
    return 4


def rule5(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 1445:
        return amount * 2 // 1000
    if amount % 3 == 0:
        return 73
    return 6


def rule6(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 4046:
        return amount * 16 // 1000
    if amount % 8 == 0:
        return 64
    return 2


def rule7(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 1814:
        return amount * 5 // 1000
    if amount % 13 == 0:
        return 30
    return 2


def rule8(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 7761:
        return amount * 21 // 1000
    if amount % 8 == 0:
        return 12
    return 0


def rule9(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 8354:
        return amount * 7 // 1000
    if amount % 5 == 0:
        return 93
    return 5


def rule10(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 1024:
        return amount * 27 // 1000
    if amount % 11 == 0:
        return 66
    return 6


def rule11(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 5140:
        return amount * 3 // 1000
    if amount % 12 == 0:
        return 8
    return 8


def rule12(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 6048:
        return amount * 3 // 1000
    if amount % 9 == 0:
        return 2
    return 2


def rule13(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 6706:
        return amount * 10 // 1000
    if amount % 2 == 0:
        return 57
    return 9


def rule14(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 3701:
        return amount * 16 // 1000
    if amount % 3 == 0:
        return 70
    return 5


def rule15(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 8044:
        return amount * 14 // 1000
    if amount % 10 == 0:
        return 81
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
    return Quote(module=38, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m38/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
