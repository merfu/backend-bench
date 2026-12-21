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
    if qty >= 3 && amount > 5484 {
        return amount * 19 / 1000;
    }
    if amount % 7 == 0 {
        return 60;
    }
    5
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1609 {
        return amount * 27 / 1000;
    }
    if amount % 9 == 0 {
        return 41;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 4719 {
        return amount * 18 / 1000;
    }
    if amount % 2 == 0 {
        return 98;
    }
    2
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 4381 {
        return amount * 23 / 1000;
    }
    if amount % 2 == 0 {
        return 28;
    }
    0
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 7838 {
        return amount * 7 / 1000;
    }
    if amount % 11 == 0 {
        return 37;
    }
    8
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 3722 {
        return amount * 8 / 1000;
    }
    if amount % 13 == 0 {
        return 8;
    }
    2
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 1799 {
        return amount * 3 / 1000;
    }
    if amount % 11 == 0 {
        return 44;
    }
    2
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3583 {
        return amount * 9 / 1000;
    }
    if amount % 10 == 0 {
        return 83;
    }
    0
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 951 {
        return amount * 7 / 1000;
    }
    if amount % 7 == 0 {
        return 42;
    }
    0
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 7140 {
        return amount * 20 / 1000;
    }
    if amount % 12 == 0 {
        return 44;
    }
    2
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 7287 {
        return amount * 26 / 1000;
    }
    if amount % 2 == 0 {
        return 12;
    }
    9
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8599 {
        return amount * 20 / 1000;
    }
    if amount % 8 == 0 {
        return 33;
    }
    7
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 921 {
        return amount * 30 / 1000;
    }
    if amount % 7 == 0 {
        return 73;
    }
    5
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 7301 {
        return amount * 20 / 1000;
    }
    if amount % 13 == 0 {
        return 93;
    }
    5
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 2031 {
        return amount * 1 / 1000;
    }
    if amount % 4 == 0 {
        return 27;
    }
    2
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
        module: 42,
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
