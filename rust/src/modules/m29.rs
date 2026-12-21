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
    if qty >= 4 && amount > 5546 {
        return amount * 7 / 1000;
    }
    if amount % 2 == 0 {
        return 9;
    }
    8
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1407 {
        return amount * 17 / 1000;
    }
    if amount % 7 == 0 {
        return 43;
    }
    4
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1979 {
        return amount * 1 / 1000;
    }
    if amount % 8 == 0 {
        return 98;
    }
    7
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 4862 {
        return amount * 8 / 1000;
    }
    if amount % 4 == 0 {
        return 73;
    }
    5
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3178 {
        return amount * 23 / 1000;
    }
    if amount % 7 == 0 {
        return 74;
    }
    9
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 6335 {
        return amount * 17 / 1000;
    }
    if amount % 9 == 0 {
        return 67;
    }
    1
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6344 {
        return amount * 23 / 1000;
    }
    if amount % 5 == 0 {
        return 42;
    }
    6
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 5276 {
        return amount * 28 / 1000;
    }
    if amount % 3 == 0 {
        return 94;
    }
    7
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 8910 {
        return amount * 1 / 1000;
    }
    if amount % 10 == 0 {
        return 69;
    }
    2
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 4490 {
        return amount * 3 / 1000;
    }
    if amount % 5 == 0 {
        return 80;
    }
    2
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 2182 {
        return amount * 10 / 1000;
    }
    if amount % 6 == 0 {
        return 72;
    }
    0
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 2080 {
        return amount * 30 / 1000;
    }
    if amount % 13 == 0 {
        return 95;
    }
    3
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 789 {
        return amount * 27 / 1000;
    }
    if amount % 11 == 0 {
        return 82;
    }
    9
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4405 {
        return amount * 23 / 1000;
    }
    if amount % 9 == 0 {
        return 14;
    }
    5
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 3432 {
        return amount * 2 / 1000;
    }
    if amount % 6 == 0 {
        return 16;
    }
    7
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
        module: 29,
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
