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
    if qty >= 9 and amount > 4086:
        return amount * 26 // 1000
    if amount % 8 == 0:
        return 60
    return 3


def rule2(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 2618:
        return amount * 30 // 1000
    if amount % 3 == 0:
        return 82
    return 3


def rule3(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 4202:
        return amount * 27 // 1000
    if amount % 4 == 0:
        return 46
    return 6


def rule4(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 5322:
        return amount * 25 // 1000
    if amount % 10 == 0:
        return 84
    return 2


def rule5(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 6312:
        return amount * 26 // 1000
    if amount % 5 == 0:
        return 35
    return 6


def rule6(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 7481:
        return amount * 22 // 1000
    if amount % 4 == 0:
        return 62
    return 0


def rule7(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 6365:
        return amount * 8 // 1000
    if amount % 12 == 0:
        return 39
    return 5


def rule8(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 8444:
        return amount * 14 // 1000
    if amount % 11 == 0:
        return 82
    return 1


def rule9(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 3002:
        return amount * 30 // 1000
    if amount % 6 == 0:
        return 50
    return 0


def rule10(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 5819:
        return amount * 26 // 1000
    if amount % 4 == 0:
        return 68
    return 5


def rule11(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 688:
        return amount * 7 // 1000
    if amount % 3 == 0:
        return 84
    return 4


def rule12(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2163:
        return amount * 19 // 1000
    if amount % 4 == 0:
        return 30
    return 2


def rule13(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 6176:
        return amount * 26 // 1000
    if amount % 4 == 0:
        return 27
    return 6


def rule14(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 3251:
        return amount * 20 // 1000
    if amount % 13 == 0:
        return 78
    return 1


def rule15(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 5366:
        return amount * 7 // 1000
    if amount % 9 == 0:
        return 89
    return 3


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
    return Quote(module=22, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m22/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
