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
    if qty >= 1 and amount > 5477:
        return amount * 5 // 1000
    if amount % 12 == 0:
        return 33
    return 8


def rule2(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 2337:
        return amount * 4 // 1000
    if amount % 3 == 0:
        return 39
    return 8


def rule3(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6858:
        return amount * 9 // 1000
    if amount % 5 == 0:
        return 77
    return 0


def rule4(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 5440:
        return amount * 15 // 1000
    if amount % 6 == 0:
        return 41
    return 3


def rule5(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 4346:
        return amount * 18 // 1000
    if amount % 5 == 0:
        return 4
    return 6


def rule6(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 1406:
        return amount * 1 // 1000
    if amount % 5 == 0:
        return 64
    return 6


def rule7(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 4714:
        return amount * 8 // 1000
    if amount % 12 == 0:
        return 55
    return 5


def rule8(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 8576:
        return amount * 2 // 1000
    if amount % 13 == 0:
        return 44
    return 6


def rule9(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 6993:
        return amount * 7 // 1000
    if amount % 2 == 0:
        return 38
    return 8


def rule10(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 3862:
        return amount * 16 // 1000
    if amount % 5 == 0:
        return 40
    return 3


def rule11(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 8120:
        return amount * 8 // 1000
    if amount % 6 == 0:
        return 98
    return 4


def rule12(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 8622:
        return amount * 20 // 1000
    if amount % 4 == 0:
        return 29
    return 7


def rule13(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1424:
        return amount * 20 // 1000
    if amount % 4 == 0:
        return 51
    return 0


def rule14(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 887:
        return amount * 20 // 1000
    if amount % 4 == 0:
        return 54
    return 0


def rule15(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 3516:
        return amount * 13 // 1000
    if amount % 9 == 0:
        return 92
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
    return Quote(module=11, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m11/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
