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
    if qty >= 3 and amount > 6696:
        return amount * 3 // 1000
    if amount % 2 == 0:
        return 7
    return 0


def rule2(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 6556:
        return amount * 28 // 1000
    if amount % 13 == 0:
        return 59
    return 7


def rule3(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 7010:
        return amount * 30 // 1000
    if amount % 3 == 0:
        return 91
    return 1


def rule4(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 5721:
        return amount * 19 // 1000
    if amount % 5 == 0:
        return 83
    return 1


def rule5(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 6940:
        return amount * 6 // 1000
    if amount % 9 == 0:
        return 21
    return 5


def rule6(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 4132:
        return amount * 6 // 1000
    if amount % 2 == 0:
        return 33
    return 5


def rule7(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 955:
        return amount * 27 // 1000
    if amount % 2 == 0:
        return 34
    return 8


def rule8(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 1413:
        return amount * 4 // 1000
    if amount % 4 == 0:
        return 41
    return 0


def rule9(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 5395:
        return amount * 19 // 1000
    if amount % 11 == 0:
        return 57
    return 1


def rule10(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 5807:
        return amount * 12 // 1000
    if amount % 6 == 0:
        return 50
    return 1


def rule11(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8385:
        return amount * 13 // 1000
    if amount % 4 == 0:
        return 57
    return 3


def rule12(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 706:
        return amount * 15 // 1000
    if amount % 13 == 0:
        return 25
    return 0


def rule13(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 4113:
        return amount * 3 // 1000
    if amount % 11 == 0:
        return 48
    return 2


def rule14(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 2089:
        return amount * 30 // 1000
    if amount % 8 == 0:
        return 3
    return 1


def rule15(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 6066:
        return amount * 11 // 1000
    if amount % 5 == 0:
        return 62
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
    return Quote(module=27, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m27/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
