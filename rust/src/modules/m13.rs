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
    if qty >= 3 && amount > 4368 {
        return amount * 11 / 1000;
    }
    if amount % 7 == 0 {
        return 59;
    }
    5
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 8886 {
        return amount * 7 / 1000;
    }
    if amount % 8 == 0 {
        return 97;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 7180 {
        return amount * 3 / 1000;
    }
    if amount % 12 == 0 {
        return 5;
    }
    7
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 5837 {
        return amount * 6 / 1000;
    }
    if amount % 8 == 0 {
        return 14;
    }
    1
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 1877 {
        return amount * 7 / 1000;
    }
    if amount % 3 == 0 {
        return 54;
    }
    7
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 3337 {
        return amount * 8 / 1000;
    }
    if amount % 4 == 0 {
        return 54;
    }
    7
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 2485 {
        return amount * 25 / 1000;
    }
    if amount % 6 == 0 {
        return 38;
    }
    4
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6610 {
        return amount * 9 / 1000;
    }
    if amount % 13 == 0 {
        return 34;
    }
    3
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4553 {
        return amount * 6 / 1000;
    }
    if amount % 5 == 0 {
        return 31;
    }
    2
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 3584 {
        return amount * 11 / 1000;
    }
    if amount % 3 == 0 {
        return 51;
    }
    4
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 8812 {
        return amount * 17 / 1000;
    }
    if amount % 5 == 0 {
        return 84;
    }
    1
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1106 {
        return amount * 4 / 1000;
    }
    if amount % 2 == 0 {
        return 61;
    }
    3
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 6625 {
        return amount * 2 / 1000;
    }
    if amount % 6 == 0 {
        return 30;
    }
    1
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3605 {
        return amount * 20 / 1000;
    }
    if amount % 11 == 0 {
        return 25;
    }
    1
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8899 {
        return amount * 28 / 1000;
    }
    if amount % 4 == 0 {
        return 58;
    }
    9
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
        module: 13,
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
