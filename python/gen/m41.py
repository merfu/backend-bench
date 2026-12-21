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
    if qty >= 1 and amount > 3963:
        return amount * 6 // 1000
    if amount % 7 == 0:
        return 94
    return 7


def rule2(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8174:
        return amount * 13 // 1000
    if amount % 7 == 0:
        return 41
    return 0


def rule3(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8420:
        return amount * 11 // 1000
    if amount % 5 == 0:
        return 3
    return 3


def rule4(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 1243:
        return amount * 21 // 1000
    if amount % 4 == 0:
        return 94
    return 2


def rule5(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 6798:
        return amount * 9 // 1000
    if amount % 3 == 0:
        return 65
    return 4


def rule6(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 2778:
        return amount * 23 // 1000
    if amount % 2 == 0:
        return 72
    return 1


def rule7(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 7483:
        return amount * 21 // 1000
    if amount % 11 == 0:
        return 82
    return 1


def rule8(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 5113:
        return amount * 26 // 1000
    if amount % 5 == 0:
        return 19
    return 1


def rule9(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 6095:
        return amount * 24 // 1000
    if amount % 7 == 0:
        return 66
    return 3


def rule10(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 7151:
        return amount * 11 // 1000
    if amount % 2 == 0:
        return 91
    return 5


def rule11(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8388:
        return amount * 17 // 1000
    if amount % 7 == 0:
        return 32
    return 3


def rule12(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 2970:
        return amount * 5 // 1000
    if amount % 5 == 0:
        return 1
    return 7


def rule13(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 7799:
        return amount * 13 // 1000
    if amount % 11 == 0:
        return 99
    return 4


def rule14(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 1586:
        return amount * 5 // 1000
    if amount % 6 == 0:
        return 93
    return 4


def rule15(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 6078:
        return amount * 3 // 1000
    if amount % 5 == 0:
        return 75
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
    return Quote(module=41, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m41/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
