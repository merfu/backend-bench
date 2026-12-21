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
    if qty >= 4 && amount > 3870 {
        return amount * 7 / 1000;
    }
    if amount % 3 == 0 {
        return 5;
    }
    0
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5208 {
        return amount * 16 / 1000;
    }
    if amount % 3 == 0 {
        return 17;
    }
    1
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 5324 {
        return amount * 11 / 1000;
    }
    if amount % 7 == 0 {
        return 55;
    }
    4
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 6249 {
        return amount * 9 / 1000;
    }
    if amount % 6 == 0 {
        return 7;
    }
    5
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8753 {
        return amount * 16 / 1000;
    }
    if amount % 6 == 0 {
        return 80;
    }
    0
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1011 {
        return amount * 14 / 1000;
    }
    if amount % 10 == 0 {
        return 99;
    }
    1
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8183 {
        return amount * 23 / 1000;
    }
    if amount % 2 == 0 {
        return 69;
    }
    9
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 1989 {
        return amount * 19 / 1000;
    }
    if amount % 6 == 0 {
        return 22;
    }
    6
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3810 {
        return amount * 10 / 1000;
    }
    if amount % 2 == 0 {
        return 1;
    }
    5
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 2067 {
        return amount * 16 / 1000;
    }
    if amount % 13 == 0 {
        return 24;
    }
    7
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8940 {
        return amount * 9 / 1000;
    }
    if amount % 11 == 0 {
        return 21;
    }
    4
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 4293 {
        return amount * 16 / 1000;
    }
    if amount % 4 == 0 {
        return 15;
    }
    1
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 2213 {
        return amount * 21 / 1000;
    }
    if amount % 7 == 0 {
        return 46;
    }
    1
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 6965 {
        return amount * 29 / 1000;
    }
    if amount % 13 == 0 {
        return 12;
    }
    6
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 6594 {
        return amount * 7 / 1000;
    }
    if amount % 6 == 0 {
        return 34;
    }
    6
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
        module: 19,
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
