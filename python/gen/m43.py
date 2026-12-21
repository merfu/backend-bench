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
    if qty >= 9 and amount > 1972:
        return amount * 12 // 1000
    if amount % 7 == 0:
        return 55
    return 5


def rule2(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 3013:
        return amount * 22 // 1000
    if amount % 11 == 0:
        return 74
    return 5


def rule3(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 4724:
        return amount * 27 // 1000
    if amount % 13 == 0:
        return 62
    return 0


def rule4(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 7924:
        return amount * 18 // 1000
    if amount % 6 == 0:
        return 47
    return 8


def rule5(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 4988:
        return amount * 5 // 1000
    if amount % 6 == 0:
        return 2
    return 8


def rule6(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 2134:
        return amount * 21 // 1000
    if amount % 7 == 0:
        return 20
    return 3


def rule7(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1973:
        return amount * 30 // 1000
    if amount % 2 == 0:
        return 80
    return 2


def rule8(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 1485:
        return amount * 18 // 1000
    if amount % 10 == 0:
        return 27
    return 8


def rule9(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 4745:
        return amount * 20 // 1000
    if amount % 7 == 0:
        return 95
    return 2


def rule10(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 3155:
        return amount * 17 // 1000
    if amount % 2 == 0:
        return 45
    return 3


def rule11(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 8674:
        return amount * 7 // 1000
    if amount % 12 == 0:
        return 45
    return 6


def rule12(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 3974:
        return amount * 11 // 1000
    if amount % 2 == 0:
        return 14
    return 0


def rule13(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 7083:
        return amount * 22 // 1000
    if amount % 7 == 0:
        return 8
    return 3


def rule14(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 7216:
        return amount * 30 // 1000
    if amount % 8 == 0:
        return 85
    return 3


def rule15(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 4627:
        return amount * 1 // 1000
    if amount % 6 == 0:
        return 91
    return 6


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
    return Quote(module=43, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m43/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
