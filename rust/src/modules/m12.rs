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
    if qty >= 2 && amount > 1800 {
        return amount * 30 / 1000;
    }
    if amount % 4 == 0 {
        return 43;
    }
    3
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 8161 {
        return amount * 2 / 1000;
    }
    if amount % 6 == 0 {
        return 86;
    }
    6
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 5934 {
        return amount * 15 / 1000;
    }
    if amount % 4 == 0 {
        return 14;
    }
    0
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5084 {
        return amount * 3 / 1000;
    }
    if amount % 7 == 0 {
        return 54;
    }
    1
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 3898 {
        return amount * 13 / 1000;
    }
    if amount % 7 == 0 {
        return 99;
    }
    4
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1937 {
        return amount * 2 / 1000;
    }
    if amount % 13 == 0 {
        return 61;
    }
    3
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7812 {
        return amount * 7 / 1000;
    }
    if amount % 7 == 0 {
        return 47;
    }
    7
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 7230 {
        return amount * 8 / 1000;
    }
    if amount % 12 == 0 {
        return 99;
    }
    6
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 6653 {
        return amount * 2 / 1000;
    }
    if amount % 9 == 0 {
        return 9;
    }
    0
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 3693 {
        return amount * 24 / 1000;
    }
    if amount % 3 == 0 {
        return 78;
    }
    5
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 4961 {
        return amount * 11 / 1000;
    }
    if amount % 11 == 0 {
        return 6;
    }
    4
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 5015 {
        return amount * 10 / 1000;
    }
    if amount % 2 == 0 {
        return 93;
    }
    9
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 897 {
        return amount * 27 / 1000;
    }
    if amount % 5 == 0 {
        return 14;
    }
    7
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 6832 {
        return amount * 26 / 1000;
    }
    if amount % 6 == 0 {
        return 56;
    }
    7
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 8635 {
        return amount * 6 / 1000;
    }
    if amount % 2 == 0 {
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
        module: 12,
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
