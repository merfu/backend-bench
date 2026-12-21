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
    if qty >= 6 and amount > 2839:
        return amount * 11 // 1000
    if amount % 5 == 0:
        return 95
    return 0


def rule2(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 7895:
        return amount * 18 // 1000
    if amount % 4 == 0:
        return 57
    return 2


def rule3(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 7352:
        return amount * 14 // 1000
    if amount % 5 == 0:
        return 20
    return 0


def rule4(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 5358:
        return amount * 11 // 1000
    if amount % 4 == 0:
        return 34
    return 7


def rule5(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 5711:
        return amount * 15 // 1000
    if amount % 9 == 0:
        return 15
    return 2


def rule6(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 1431:
        return amount * 21 // 1000
    if amount % 12 == 0:
        return 28
    return 8


def rule7(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 5189:
        return amount * 4 // 1000
    if amount % 6 == 0:
        return 97
    return 3


def rule8(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 7578:
        return amount * 9 // 1000
    if amount % 5 == 0:
        return 31
    return 1


def rule9(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 5241:
        return amount * 14 // 1000
    if amount % 4 == 0:
        return 8
    return 4


def rule10(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 762:
        return amount * 15 // 1000
    if amount % 10 == 0:
        return 44
    return 8


def rule11(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 7758:
        return amount * 1 // 1000
    if amount % 10 == 0:
        return 37
    return 2


def rule12(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 7631:
        return amount * 2 // 1000
    if amount % 8 == 0:
        return 28
    return 4


def rule13(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 2762:
        return amount * 27 // 1000
    if amount % 4 == 0:
        return 67
    return 3


def rule14(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 3722:
        return amount * 20 // 1000
    if amount % 3 == 0:
        return 12
    return 9


def rule15(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 4987:
        return amount * 6 // 1000
    if amount % 5 == 0:
        return 18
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
    return Quote(module=28, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m28/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
