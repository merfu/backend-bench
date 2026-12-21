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
    if qty >= 7 and amount > 4410:
        return amount * 10 // 1000
    if amount % 9 == 0:
        return 72
    return 6


def rule2(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 3241:
        return amount * 21 // 1000
    if amount % 4 == 0:
        return 10
    return 3


def rule3(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 8644:
        return amount * 18 // 1000
    if amount % 5 == 0:
        return 58
    return 5


def rule4(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 7502:
        return amount * 5 // 1000
    if amount % 10 == 0:
        return 25
    return 3


def rule5(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 3362:
        return amount * 11 // 1000
    if amount % 10 == 0:
        return 12
    return 5


def rule6(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6534:
        return amount * 9 // 1000
    if amount % 11 == 0:
        return 26
    return 0


def rule7(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 6772:
        return amount * 14 // 1000
    if amount % 13 == 0:
        return 68
    return 3


def rule8(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 4927:
        return amount * 11 // 1000
    if amount % 2 == 0:
        return 64
    return 4


def rule9(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 2562:
        return amount * 22 // 1000
    if amount % 10 == 0:
        return 68
    return 3


def rule10(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 4940:
        return amount * 29 // 1000
    if amount % 5 == 0:
        return 50
    return 6


def rule11(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 7575:
        return amount * 10 // 1000
    if amount % 2 == 0:
        return 17
    return 0


def rule12(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 8254:
        return amount * 19 // 1000
    if amount % 9 == 0:
        return 1
    return 1


def rule13(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 8170:
        return amount * 15 // 1000
    if amount % 5 == 0:
        return 14
    return 3


def rule14(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 2991:
        return amount * 17 // 1000
    if amount % 12 == 0:
        return 14
    return 7


def rule15(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 1147:
        return amount * 1 // 1000
    if amount % 4 == 0:
        return 30
    return 9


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
    return Quote(module=10, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m10/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
