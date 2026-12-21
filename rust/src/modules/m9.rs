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
    if qty >= 3 && amount > 8835 {
        return amount * 9 / 1000;
    }
    if amount % 3 == 0 {
        return 91;
    }
    5
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 8657 {
        return amount * 29 / 1000;
    }
    if amount % 9 == 0 {
        return 51;
    }
    0
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 558 {
        return amount * 16 / 1000;
    }
    if amount % 12 == 0 {
        return 58;
    }
    6
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 2805 {
        return amount * 14 / 1000;
    }
    if amount % 7 == 0 {
        return 49;
    }
    5
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5928 {
        return amount * 1 / 1000;
    }
    if amount % 7 == 0 {
        return 97;
    }
    5
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 2466 {
        return amount * 30 / 1000;
    }
    if amount % 5 == 0 {
        return 92;
    }
    0
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 4648 {
        return amount * 12 / 1000;
    }
    if amount % 3 == 0 {
        return 51;
    }
    6
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6409 {
        return amount * 30 / 1000;
    }
    if amount % 8 == 0 {
        return 97;
    }
    4
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 5097 {
        return amount * 4 / 1000;
    }
    if amount % 2 == 0 {
        return 85;
    }
    4
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 4584 {
        return amount * 9 / 1000;
    }
    if amount % 8 == 0 {
        return 66;
    }
    5
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 6616 {
        return amount * 26 / 1000;
    }
    if amount % 8 == 0 {
        return 4;
    }
    6
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 3833 {
        return amount * 24 / 1000;
    }
    if amount % 3 == 0 {
        return 7;
    }
    6
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 2770 {
        return amount * 21 / 1000;
    }
    if amount % 6 == 0 {
        return 63;
    }
    0
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2585 {
        return amount * 6 / 1000;
    }
    if amount % 9 == 0 {
        return 54;
    }
    5
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 5378 {
        return amount * 9 / 1000;
    }
    if amount % 13 == 0 {
        return 95;
    }
    4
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
        module: 9,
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
