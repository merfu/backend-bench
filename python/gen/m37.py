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
    if qty >= 6 and amount > 7244:
        return amount * 3 // 1000
    if amount % 5 == 0:
        return 82
    return 4


def rule2(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 2737:
        return amount * 22 // 1000
    if amount % 13 == 0:
        return 63
    return 7


def rule3(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 4460:
        return amount * 1 // 1000
    if amount % 10 == 0:
        return 89
    return 7


def rule4(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 6258:
        return amount * 23 // 1000
    if amount % 6 == 0:
        return 18
    return 2


def rule5(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 5965:
        return amount * 21 // 1000
    if amount % 3 == 0:
        return 71
    return 6


def rule6(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 3036:
        return amount * 20 // 1000
    if amount % 9 == 0:
        return 99
    return 6


def rule7(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 2375:
        return amount * 23 // 1000
    if amount % 6 == 0:
        return 2
    return 5


def rule8(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 3882:
        return amount * 2 // 1000
    if amount % 2 == 0:
        return 36
    return 4


def rule9(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 2311:
        return amount * 23 // 1000
    if amount % 6 == 0:
        return 58
    return 1


def rule10(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 5816:
        return amount * 15 // 1000
    if amount % 9 == 0:
        return 73
    return 5


def rule11(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 3254:
        return amount * 18 // 1000
    if amount % 3 == 0:
        return 6
    return 0


def rule12(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 8454:
        return amount * 3 // 1000
    if amount % 13 == 0:
        return 92
    return 5


def rule13(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2282:
        return amount * 21 // 1000
    if amount % 9 == 0:
        return 56
    return 7


def rule14(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 5772:
        return amount * 1 // 1000
    if amount % 7 == 0:
        return 12
    return 4


def rule15(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 4530:
        return amount * 3 // 1000
    if amount % 4 == 0:
        return 96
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
    return Quote(module=37, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m37/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
