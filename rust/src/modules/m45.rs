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
    if qty >= 3 && amount > 8703 {
        return amount * 4 / 1000;
    }
    if amount % 10 == 0 {
        return 46;
    }
    7
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6225 {
        return amount * 7 / 1000;
    }
    if amount % 5 == 0 {
        return 94;
    }
    1
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 3403 {
        return amount * 1 / 1000;
    }
    if amount % 6 == 0 {
        return 35;
    }
    1
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3718 {
        return amount * 17 / 1000;
    }
    if amount % 2 == 0 {
        return 53;
    }
    8
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 4877 {
        return amount * 1 / 1000;
    }
    if amount % 7 == 0 {
        return 89;
    }
    0
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 5122 {
        return amount * 18 / 1000;
    }
    if amount % 7 == 0 {
        return 89;
    }
    6
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7041 {
        return amount * 14 / 1000;
    }
    if amount % 7 == 0 {
        return 70;
    }
    6
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 2977 {
        return amount * 13 / 1000;
    }
    if amount % 8 == 0 {
        return 53;
    }
    2
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 4417 {
        return amount * 20 / 1000;
    }
    if amount % 10 == 0 {
        return 33;
    }
    9
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 4444 {
        return amount * 27 / 1000;
    }
    if amount % 5 == 0 {
        return 85;
    }
    1
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 1051 {
        return amount * 30 / 1000;
    }
    if amount % 13 == 0 {
        return 7;
    }
    6
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 5814 {
        return amount * 22 / 1000;
    }
    if amount % 12 == 0 {
        return 57;
    }
    8
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7962 {
        return amount * 19 / 1000;
    }
    if amount % 2 == 0 {
        return 61;
    }
    7
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 6109 {
        return amount * 19 / 1000;
    }
    if amount % 10 == 0 {
        return 49;
    }
    3
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 6319 {
        return amount * 23 / 1000;
    }
    if amount % 3 == 0 {
        return 51;
    }
    8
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
        module: 45,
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
