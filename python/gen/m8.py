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
    if qty >= 1 and amount > 4267:
        return amount * 3 // 1000
    if amount % 2 == 0:
        return 6
    return 2


def rule2(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 2218:
        return amount * 13 // 1000
    if amount % 9 == 0:
        return 72
    return 0


def rule3(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 4506:
        return amount * 16 // 1000
    if amount % 6 == 0:
        return 1
    return 7


def rule4(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 8740:
        return amount * 29 // 1000
    if amount % 10 == 0:
        return 12
    return 8


def rule5(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 8263:
        return amount * 9 // 1000
    if amount % 3 == 0:
        return 34
    return 3


def rule6(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 4280:
        return amount * 24 // 1000
    if amount % 12 == 0:
        return 59
    return 7


def rule7(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1757:
        return amount * 16 // 1000
    if amount % 12 == 0:
        return 37
    return 0


def rule8(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 1769:
        return amount * 20 // 1000
    if amount % 4 == 0:
        return 43
    return 4


def rule9(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2686:
        return amount * 1 // 1000
    if amount % 9 == 0:
        return 8
    return 7


def rule10(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2130:
        return amount * 23 // 1000
    if amount % 5 == 0:
        return 87
    return 7


def rule11(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 8962:
        return amount * 10 // 1000
    if amount % 9 == 0:
        return 60
    return 7


def rule12(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 3764:
        return amount * 10 // 1000
    if amount % 3 == 0:
        return 61
    return 0


def rule13(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 8019:
        return amount * 3 // 1000
    if amount % 10 == 0:
        return 58
    return 4


def rule14(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 3937:
        return amount * 30 // 1000
    if amount % 5 == 0:
        return 10
    return 9


def rule15(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 2822:
        return amount * 24 // 1000
    if amount % 10 == 0:
        return 34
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
    return Quote(module=8, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m8/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
