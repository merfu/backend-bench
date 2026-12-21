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
    if qty >= 5 and amount > 2585:
        return amount * 14 // 1000
    if amount % 3 == 0:
        return 1
    return 6


def rule2(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 2424:
        return amount * 16 // 1000
    if amount % 8 == 0:
        return 74
    return 2


def rule3(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 5076:
        return amount * 28 // 1000
    if amount % 11 == 0:
        return 78
    return 1


def rule4(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 7910:
        return amount * 23 // 1000
    if amount % 9 == 0:
        return 37
    return 5


def rule5(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 6282:
        return amount * 13 // 1000
    if amount % 10 == 0:
        return 72
    return 9


def rule6(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 5775:
        return amount * 1 // 1000
    if amount % 13 == 0:
        return 64
    return 6


def rule7(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 5415:
        return amount * 6 // 1000
    if amount % 10 == 0:
        return 39
    return 2


def rule8(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 6676:
        return amount * 19 // 1000
    if amount % 5 == 0:
        return 12
    return 5


def rule9(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 4475:
        return amount * 11 // 1000
    if amount % 5 == 0:
        return 55
    return 0


def rule10(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 1277:
        return amount * 9 // 1000
    if amount % 11 == 0:
        return 64
    return 4


def rule11(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 5618:
        return amount * 18 // 1000
    if amount % 11 == 0:
        return 56
    return 8


def rule12(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 7546:
        return amount * 13 // 1000
    if amount % 9 == 0:
        return 46
    return 0


def rule13(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 7923:
        return amount * 1 // 1000
    if amount % 12 == 0:
        return 9
    return 8


def rule14(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 2121:
        return amount * 14 // 1000
    if amount % 7 == 0:
        return 65
    return 6


def rule15(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 3026:
        return amount * 29 // 1000
    if amount % 5 == 0:
        return 54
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
    return Quote(module=32, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m32/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
