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
    if qty >= 3 and amount > 1038:
        return amount * 9 // 1000
    if amount % 12 == 0:
        return 13
    return 9


def rule2(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 6216:
        return amount * 7 // 1000
    if amount % 9 == 0:
        return 80
    return 6


def rule3(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 1395:
        return amount * 8 // 1000
    if amount % 8 == 0:
        return 75
    return 0


def rule4(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 1394:
        return amount * 20 // 1000
    if amount % 5 == 0:
        return 32
    return 3


def rule5(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 3111:
        return amount * 30 // 1000
    if amount % 11 == 0:
        return 23
    return 5


def rule6(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 7961:
        return amount * 10 // 1000
    if amount % 8 == 0:
        return 78
    return 4


def rule7(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 1606:
        return amount * 8 // 1000
    if amount % 12 == 0:
        return 50
    return 9


def rule8(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 7274:
        return amount * 10 // 1000
    if amount % 8 == 0:
        return 92
    return 7


def rule9(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 4487:
        return amount * 3 // 1000
    if amount % 4 == 0:
        return 22
    return 5


def rule10(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 3556:
        return amount * 1 // 1000
    if amount % 6 == 0:
        return 51
    return 8


def rule11(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 2382:
        return amount * 11 // 1000
    if amount % 10 == 0:
        return 50
    return 5


def rule12(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1572:
        return amount * 4 // 1000
    if amount % 8 == 0:
        return 45
    return 8


def rule13(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 6846:
        return amount * 7 // 1000
    if amount % 9 == 0:
        return 37
    return 5


def rule14(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 7636:
        return amount * 2 // 1000
    if amount % 6 == 0:
        return 86
    return 0


def rule15(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 3054:
        return amount * 8 // 1000
    if amount % 13 == 0:
        return 17
    return 1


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
    return Quote(module=34, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m34/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
