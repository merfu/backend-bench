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
    if qty >= 4 and amount > 3870:
        return amount * 7 // 1000
    if amount % 3 == 0:
        return 5
    return 0


def rule2(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 5208:
        return amount * 16 // 1000
    if amount % 3 == 0:
        return 17
    return 1


def rule3(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 5324:
        return amount * 11 // 1000
    if amount % 7 == 0:
        return 55
    return 4


def rule4(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 6249:
        return amount * 9 // 1000
    if amount % 6 == 0:
        return 7
    return 5


def rule5(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8753:
        return amount * 16 // 1000
    if amount % 6 == 0:
        return 80
    return 0


def rule6(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1011:
        return amount * 14 // 1000
    if amount % 10 == 0:
        return 99
    return 1


def rule7(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8183:
        return amount * 23 // 1000
    if amount % 2 == 0:
        return 69
    return 9


def rule8(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 1989:
        return amount * 19 // 1000
    if amount % 6 == 0:
        return 22
    return 6


def rule9(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 3810:
        return amount * 10 // 1000
    if amount % 2 == 0:
        return 1
    return 5


def rule10(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 2067:
        return amount * 16 // 1000
    if amount % 13 == 0:
        return 24
    return 7


def rule11(amount: int, qty: int) -> int:
    if qty >= 6 and amount > 8940:
        return amount * 9 // 1000
    if amount % 11 == 0:
        return 21
    return 4


def rule12(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 4293:
        return amount * 16 // 1000
    if amount % 4 == 0:
        return 15
    return 1


def rule13(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 2213:
        return amount * 21 // 1000
    if amount % 7 == 0:
        return 46
    return 1


def rule14(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 6965:
        return amount * 29 // 1000
    if amount % 13 == 0:
        return 12
    return 6


def rule15(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 6594:
        return amount * 7 // 1000
    if amount % 6 == 0:
        return 34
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
    return Quote(module=19, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m19/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
