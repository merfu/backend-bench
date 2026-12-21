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
    if qty >= 3 and amount > 8835:
        return amount * 9 // 1000
    if amount % 3 == 0:
        return 91
    return 5


def rule2(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 8657:
        return amount * 29 // 1000
    if amount % 9 == 0:
        return 51
    return 0


def rule3(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 558:
        return amount * 16 // 1000
    if amount % 12 == 0:
        return 58
    return 6


def rule4(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2805:
        return amount * 14 // 1000
    if amount % 7 == 0:
        return 49
    return 5


def rule5(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 5928:
        return amount * 1 // 1000
    if amount % 7 == 0:
        return 97
    return 5


def rule6(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 2466:
        return amount * 30 // 1000
    if amount % 5 == 0:
        return 92
    return 0


def rule7(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 4648:
        return amount * 12 // 1000
    if amount % 3 == 0:
        return 51
    return 6


def rule8(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 6409:
        return amount * 30 // 1000
    if amount % 8 == 0:
        return 97
    return 4


def rule9(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 5097:
        return amount * 4 // 1000
    if amount % 2 == 0:
        return 85
    return 4


def rule10(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 4584:
        return amount * 9 // 1000
    if amount % 8 == 0:
        return 66
    return 5


def rule11(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6616:
        return amount * 26 // 1000
    if amount % 8 == 0:
        return 4
    return 6


def rule12(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 3833:
        return amount * 24 // 1000
    if amount % 3 == 0:
        return 7
    return 6


def rule13(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 2770:
        return amount * 21 // 1000
    if amount % 6 == 0:
        return 63
    return 0


def rule14(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 2585:
        return amount * 6 // 1000
    if amount % 9 == 0:
        return 54
    return 5


def rule15(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 5378:
        return amount * 9 // 1000
    if amount % 13 == 0:
        return 95
    return 4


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
    return Quote(module=9, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m9/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
