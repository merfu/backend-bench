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
    if qty >= 3 and amount > 1934:
        return amount * 26 // 1000
    if amount % 2 == 0:
        return 52
    return 8


def rule2(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1314:
        return amount * 13 // 1000
    if amount % 6 == 0:
        return 14
    return 0


def rule3(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 3611:
        return amount * 27 // 1000
    if amount % 9 == 0:
        return 78
    return 0


def rule4(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 6661:
        return amount * 20 // 1000
    if amount % 4 == 0:
        return 81
    return 9


def rule5(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 3981:
        return amount * 2 // 1000
    if amount % 12 == 0:
        return 82
    return 7


def rule6(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 2160:
        return amount * 22 // 1000
    if amount % 4 == 0:
        return 5
    return 6


def rule7(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 719:
        return amount * 12 // 1000
    if amount % 4 == 0:
        return 40
    return 8


def rule8(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 5448:
        return amount * 6 // 1000
    if amount % 8 == 0:
        return 5
    return 5


def rule9(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 7556:
        return amount * 19 // 1000
    if amount % 12 == 0:
        return 75
    return 0


def rule10(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 1145:
        return amount * 27 // 1000
    if amount % 3 == 0:
        return 54
    return 9


def rule11(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 7814:
        return amount * 3 // 1000
    if amount % 2 == 0:
        return 88
    return 6


def rule12(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 8289:
        return amount * 25 // 1000
    if amount % 8 == 0:
        return 71
    return 1


def rule13(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 8236:
        return amount * 7 // 1000
    if amount % 4 == 0:
        return 81
    return 0


def rule14(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 578:
        return amount * 1 // 1000
    if amount % 12 == 0:
        return 86
    return 1


def rule15(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 4075:
        return amount * 28 // 1000
    if amount % 3 == 0:
        return 17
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
    return Quote(module=24, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m24/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
