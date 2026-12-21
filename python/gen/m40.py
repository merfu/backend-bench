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
    if qty >= 4 and amount > 8031:
        return amount * 10 // 1000
    if amount % 3 == 0:
        return 91
    return 2


def rule2(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1936:
        return amount * 20 // 1000
    if amount % 5 == 0:
        return 73
    return 1


def rule3(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 3252:
        return amount * 12 // 1000
    if amount % 13 == 0:
        return 44
    return 0


def rule4(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2510:
        return amount * 8 // 1000
    if amount % 7 == 0:
        return 66
    return 8


def rule5(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8511:
        return amount * 2 // 1000
    if amount % 11 == 0:
        return 46
    return 1


def rule6(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 5863:
        return amount * 26 // 1000
    if amount % 11 == 0:
        return 15
    return 0


def rule7(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 4671:
        return amount * 12 // 1000
    if amount % 5 == 0:
        return 89
    return 7


def rule8(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 7706:
        return amount * 4 // 1000
    if amount % 2 == 0:
        return 63
    return 1


def rule9(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 4733:
        return amount * 6 // 1000
    if amount % 4 == 0:
        return 71
    return 4


def rule10(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 2863:
        return amount * 19 // 1000
    if amount % 6 == 0:
        return 69
    return 4


def rule11(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 726:
        return amount * 1 // 1000
    if amount % 7 == 0:
        return 20
    return 7


def rule12(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 8429:
        return amount * 28 // 1000
    if amount % 2 == 0:
        return 5
    return 1


def rule13(amount: int, qty: int) -> int:
    if qty >= 3 and amount > 6931:
        return amount * 27 // 1000
    if amount % 9 == 0:
        return 21
    return 7


def rule14(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 4255:
        return amount * 28 // 1000
    if amount % 11 == 0:
        return 67
    return 1


def rule15(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 5894:
        return amount * 17 // 1000
    if amount % 5 == 0:
        return 40
    return 2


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
    return Quote(module=40, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m40/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
