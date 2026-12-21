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
    if qty >= 5 and amount > 5777:
        return amount * 3 // 1000
    if amount % 12 == 0:
        return 70
    return 3


def rule2(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 4797:
        return amount * 30 // 1000
    if amount % 9 == 0:
        return 93
    return 5


def rule3(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 8308:
        return amount * 19 // 1000
    if amount % 5 == 0:
        return 19
    return 1


def rule4(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 6465:
        return amount * 17 // 1000
    if amount % 5 == 0:
        return 68
    return 2


def rule5(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 4409:
        return amount * 22 // 1000
    if amount % 4 == 0:
        return 20
    return 7


def rule6(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 1208:
        return amount * 11 // 1000
    if amount % 8 == 0:
        return 47
    return 6


def rule7(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 7217:
        return amount * 5 // 1000
    if amount % 13 == 0:
        return 33
    return 6


def rule8(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 6476:
        return amount * 12 // 1000
    if amount % 12 == 0:
        return 67
    return 8


def rule9(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 7918:
        return amount * 22 // 1000
    if amount % 3 == 0:
        return 36
    return 6


def rule10(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 7810:
        return amount * 23 // 1000
    if amount % 3 == 0:
        return 58
    return 7


def rule11(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 8976:
        return amount * 5 // 1000
    if amount % 2 == 0:
        return 88
    return 2


def rule12(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8508:
        return amount * 17 // 1000
    if amount % 12 == 0:
        return 31
    return 9


def rule13(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 6072:
        return amount * 26 // 1000
    if amount % 8 == 0:
        return 33
    return 0


def rule14(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 3790:
        return amount * 1 // 1000
    if amount % 11 == 0:
        return 34
    return 0


def rule15(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 5522:
        return amount * 23 // 1000
    if amount % 10 == 0:
        return 36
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
    return Quote(module=46, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m46/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
