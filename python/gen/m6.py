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
    if qty >= 7 and amount > 5931:
        return amount * 17 // 1000
    if amount % 11 == 0:
        return 38
    return 8


def rule2(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 2348:
        return amount * 30 // 1000
    if amount % 5 == 0:
        return 14
    return 1


def rule3(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 4955:
        return amount * 2 // 1000
    if amount % 4 == 0:
        return 35
    return 2


def rule4(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 4737:
        return amount * 13 // 1000
    if amount % 4 == 0:
        return 69
    return 8


def rule5(amount: int, qty: int) -> int:
    if qty >= 8 and amount > 5858:
        return amount * 3 // 1000
    if amount % 6 == 0:
        return 8
    return 2


def rule6(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 1686:
        return amount * 9 // 1000
    if amount % 2 == 0:
        return 82
    return 1


def rule7(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 1872:
        return amount * 20 // 1000
    if amount % 5 == 0:
        return 9
    return 4


def rule8(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 7934:
        return amount * 1 // 1000
    if amount % 7 == 0:
        return 71
    return 6


def rule9(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 2617:
        return amount * 2 // 1000
    if amount % 10 == 0:
        return 91
    return 3


def rule10(amount: int, qty: int) -> int:
    if qty >= 2 and amount > 3145:
        return amount * 9 // 1000
    if amount % 2 == 0:
        return 24
    return 3


def rule11(amount: int, qty: int) -> int:
    if qty >= 5 and amount > 5497:
        return amount * 17 // 1000
    if amount % 5 == 0:
        return 38
    return 7


def rule12(amount: int, qty: int) -> int:
    if qty >= 9 and amount > 3414:
        return amount * 9 // 1000
    if amount % 7 == 0:
        return 3
    return 4


def rule13(amount: int, qty: int) -> int:
    if qty >= 1 and amount > 751:
        return amount * 1 // 1000
    if amount % 13 == 0:
        return 65
    return 8


def rule14(amount: int, qty: int) -> int:
    if qty >= 4 and amount > 8925:
        return amount * 16 // 1000
    if amount % 5 == 0:
        return 58
    return 1


def rule15(amount: int, qty: int) -> int:
    if qty >= 7 and amount > 8610:
        return amount * 18 // 1000
    if amount % 8 == 0:
        return 65
    return 4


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
    return Quote(module=6, customer=req.customer, items=len(req.items), subtotal_cents=sub,
                 discount_cents=discount, tax_cents=tax, total_cents=sub - discount + tax)


@router.post("/m6/quote")
async def quote(req: Request) -> Quote:
    return calculate(req)
