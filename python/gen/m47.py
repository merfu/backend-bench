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
    if qty >= 5 and amount > 4462:
        return amount * 9 // 1000
    if amount % 9 == 0:
        return 12
    return 8


def rule2(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 1955:
        return amount * 7 // 1000
    if amount % 4 == 0:
        return 55
    return 4


def rule3(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 1219:
        return amount * 23 // 1000
    if amount % 9 == 0:
        return 49
    return 5


def rule4(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 5337:
        return amount * 14 // 1000
    if amount % 8 == 0:
        return 83
    return 9


def rule5(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 6272:
        return amount * 8 // 1000
    if amount % 8 == 0:
        return 75
    return 2


def rule6(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6600:
        return amount * 3 // 1000
    if amount % 12 == 0:
        return 27
    return 5


def rule7(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 1809:
        return amount * 25 // 1000
    if amount % 9 == 0:
        return 49
    return 6


def rule8(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 7294:
        return amount * 16 // 1000
    if amount % 12 == 0:
        return 97
    return 0


def rule9(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 8078:
        return amount * 30 // 1000
    if amount % 9 == 0:
        return 90
    return 6


def rule10(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 8259:
        return amount * 6 // 1000
    if amount % 3 == 0:
        return 57
    return 6


def rule11(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 2716:
        return amount * 17 // 1000
    if amount % 2 == 0:
        return 86
    return 3


def rule12(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 7081:
        return amount * 18 // 1000
    if amount % 2 == 0:
        return 88
    return 4


def rule13(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 5909:
        return amount * 25 // 1000
    if amount % 8 == 0:
        return 99
    return 7


def rule14(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 1975:
        return amount * 8 // 1000
    if amount % 3 == 0:
        return 74
    return 0


def rule15(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 8641:
        return amount * 3 // 1000
    if amount % 5 == 0:
        return 73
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
    return Quote(module=47, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m47/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
