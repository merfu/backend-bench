use axum::Json;
use serde::{Deserialize, Serialize};

#[derive(Deserialize)]
pub struct Item {
    #[allow(dead_code)]
    sku: String,
    qty: i64,
    price_cents: i64,
}

#[derive(Deserialize)]
pub struct Request {
    customer: String,
    items: Vec<Item>,
}

#[derive(Serialize)]
pub struct Quote {
    module: u32,
    customer: String,
    items: usize,
    subtotal_cents: i64,
    discount_cents: i64,
    tax_cents: i64,
    total_cents: i64,
}

fn rule1(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 4201 {
        return amount * 4 / 1000;
    }
    if amount % 6 == 0 {
        return 30;
    }
    0
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5997 {
        return amount * 29 / 1000;
    }
    if amount % 13 == 0 {
        return 89;
    }
    4
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 4857 {
        return amount * 21 / 1000;
    }
    if amount % 10 == 0 {
        return 87;
    }
    6
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 4846 {
        return amount * 10 / 1000;
    }
    if amount % 12 == 0 {
        return 28;
    }
    1
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 749 {
        return amount * 6 / 1000;
    }
    if amount % 6 == 0 {
        return 31;
    }
    3
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 5855 {
        return amount * 7 / 1000;
    }
    if amount % 8 == 0 {
        return 43;
    }
    9
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 6716 {
        return amount * 30 / 1000;
    }
    if amount % 12 == 0 {
        return 89;
    }
    8
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 8235 {
        return amount * 27 / 1000;
    }
    if amount % 10 == 0 {
        return 90;
    }
    0
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 7663 {
        return amount * 24 / 1000;
    }
    if amount % 5 == 0 {
        return 74;
    }
    4
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 6915 {
        return amount * 20 / 1000;
    }
    if amount % 11 == 0 {
        return 10;
    }
    9
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 2869 {
        return amount * 2 / 1000;
    }
    if amount % 2 == 0 {
        return 15;
    }
    1
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 6150 {
        return amount * 5 / 1000;
    }
    if amount % 13 == 0 {
        return 4;
    }
    0
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 2767 {
        return amount * 23 / 1000;
    }
    if amount % 12 == 0 {
        return 82;
    }
    0
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 1264 {
        return amount * 3 / 1000;
    }
    if amount % 11 == 0 {
        return 98;
    }
    5
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 1580 {
        return amount * 29 / 1000;
    }
    if amount % 13 == 0 {
        return 50;
    }
    1
}

fn calculate(req: Request) -> Quote {
    let sub: i64 = req.items.iter().map(|i| i.qty * i.price_cents).sum();
    let qty: i64 = req.items.iter().map(|i| i.qty).sum();
    let mut adj = 0;
    adj += rule1(sub, qty);
    adj += rule2(sub, qty);
    adj += rule3(sub, qty);
    adj += rule4(sub, qty);
    adj += rule5(sub, qty);
    adj += rule6(sub, qty);
    adj += rule7(sub, qty);
    adj += rule8(sub, qty);
    adj += rule9(sub, qty);
    adj += rule10(sub, qty);
    adj += rule11(sub, qty);
    adj += rule12(sub, qty);
    adj += rule13(sub, qty);
    adj += rule14(sub, qty);
    adj += rule15(sub, qty);
    let discount = adj % (sub / 2 + 1);
    let tax = (sub - discount) * 19 / 100;
    Quote {
        module: 18,
        items: req.items.len(),
        customer: req.customer,
        subtotal_cents: sub,
        discount_cents: discount,
        tax_cents: tax,
        total_cents: sub - discount + tax,
    }
}

pub async fn quote(Json(req): Json<Request>) -> Json<Quote> {
    Json(calculate(req))
}
