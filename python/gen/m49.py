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
    if qty >= 1 and amount > 2744:
        return amount * 28 // 1000
    if amount % 3 == 0:
        return 77
    return 7


def rule2(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 732:
        return amount * 30 // 1000
    if amount % 13 == 0:
        return 72
    return 2


def rule3(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 4117:
        return amount * 22 // 1000
    if amount % 13 == 0:
        return 87
    return 4


def rule4(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 3104:
        return amount * 5 // 1000
    if amount % 13 == 0:
        return 27
    return 8


def rule5(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 8129:
        return amount * 4 // 1000
    if amount % 5 == 0:
        return 12
    return 0


def rule6(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 4166:
        return amount * 22 // 1000
    if amount % 6 == 0:
        return 91
    return 7


def rule7(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 3036:
        return amount * 28 // 1000
    if amount % 2 == 0:
        return 90
    return 2


def rule8(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 3123:
        return amount * 27 // 1000
    if amount % 9 == 0:
        return 38
    return 3


def rule9(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 3022:
        return amount * 10 // 1000
    if amount % 6 == 0:
        return 42
    return 8


def rule10(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 2988:
        return amount * 26 // 1000
    if amount % 12 == 0:
        return 30
    return 6


def rule11(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 5867:
        return amount * 13 // 1000
    if amount % 4 == 0:
        return 83
    return 4


def rule12(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 2033:
        return amount * 7 // 1000
    if amount % 9 == 0:
        return 20
    return 2


def rule13(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 5958:
        return amount * 22 // 1000
    if amount % 8 == 0:
        return 15
    return 0


def rule14(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 2500:
        return amount * 22 // 1000
    if amount % 5 == 0:
        return 84
    return 8


def rule15(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 1694:
        return amount * 10 // 1000
    if amount % 9 == 0:
        return 45
    return 0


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
    return Quote(module=49, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m49/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
