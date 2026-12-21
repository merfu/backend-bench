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
    if qty >= 3 and amount > 8501:
        return amount * 8 // 1000
    if amount % 11 == 0:
        return 84
    return 0


def rule2(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 1391:
        return amount * 1 // 1000
    if amount % 11 == 0:
        return 46
    return 4


def rule3(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 6351:
        return amount * 18 // 1000
    if amount % 5 == 0:
        return 53
    return 9


def rule4(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2690:
        return amount * 7 // 1000
    if amount % 7 == 0:
        return 80
    return 7


def rule5(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 2707:
        return amount * 1 // 1000
    if amount % 5 == 0:
        return 91
    return 2


def rule6(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 2069:
        return amount * 3 // 1000
    if amount % 12 == 0:
        return 19
    return 4


def rule7(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 4829:
        return amount * 1 // 1000
    if amount % 2 == 0:
        return 83
    return 8


def rule8(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 7770:
        return amount * 20 // 1000
    if amount % 10 == 0:
        return 94
    return 7


def rule9(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 3204:
        return amount * 29 // 1000
    if amount % 2 == 0:
        return 6
    return 0


def rule10(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 913:
        return amount * 13 // 1000
    if amount % 4 == 0:
        return 31
    return 2


def rule11(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 2218:
        return amount * 1 // 1000
    if amount % 11 == 0:
        return 71
    return 3


def rule12(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 7269:
        return amount * 7 // 1000
    if amount % 10 == 0:
        return 78
    return 8


def rule13(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 3361:
        return amount * 17 // 1000
    if amount % 6 == 0:
        return 9
    return 4


def rule14(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 8330:
        return amount * 23 // 1000
    if amount % 10 == 0:
        return 1
    return 6


def rule15(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 8122:
        return amount * 3 // 1000
    if amount % 13 == 0:
        return 84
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
    return Quote(module=17, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m17/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
