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
    if qty >= 1 and amount > 5012:
        return amount * 24 // 1000
    if amount % 11 == 0:
        return 32
    return 7


def rule2(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 1321:
        return amount * 12 // 1000
    if amount % 13 == 0:
        return 92
    return 2


def rule3(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 5302:
        return amount * 21 // 1000
    if amount % 10 == 0:
        return 91
    return 7


def rule4(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 4662:
        return amount * 30 // 1000
    if amount % 2 == 0:
        return 92
    return 0


def rule5(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 1492:
        return amount * 1 // 1000
    if amount % 12 == 0:
        return 88
    return 9


def rule6(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 6872:
        return amount * 10 // 1000
    if amount % 6 == 0:
        return 94
    return 9


def rule7(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 8468:
        return amount * 20 // 1000
    if amount % 2 == 0:
        return 41
    return 5


def rule8(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 8197:
        return amount * 22 // 1000
    if amount % 4 == 0:
        return 19
    return 1


def rule9(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 3187:
        return amount * 21 // 1000
    if amount % 8 == 0:
        return 62
    return 6


def rule10(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 4956:
        return amount * 26 // 1000
    if amount % 11 == 0:
        return 43
    return 4


def rule11(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 1493:
        return amount * 20 // 1000
    if amount % 12 == 0:
        return 91
    return 9


def rule12(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 753:
        return amount * 27 // 1000
    if amount % 4 == 0:
        return 77
    return 4


def rule13(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 4532:
        return amount * 13 // 1000
    if amount % 8 == 0:
        return 88
    return 6


def rule14(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 7893:
        return amount * 10 // 1000
    if amount % 13 == 0:
        return 1
    return 5


def rule15(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 4891:
        return amount * 14 // 1000
    if amount % 4 == 0:
        return 76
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
    return Quote(module=25, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m25/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
