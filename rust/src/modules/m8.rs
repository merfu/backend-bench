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
    if qty >= 1 && amount > 4267 {
        return amount * 3 / 1000;
    }
    if amount % 2 == 0 {
        return 6;
    }
    2
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 2218 {
        return amount * 13 / 1000;
    }
    if amount % 9 == 0 {
        return 72;
    }
    0
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 4506 {
        return amount * 16 / 1000;
    }
    if amount % 6 == 0 {
        return 1;
    }
    7
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 8740 {
        return amount * 29 / 1000;
    }
    if amount % 10 == 0 {
        return 12;
    }
    8
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 8263 {
        return amount * 9 / 1000;
    }
    if amount % 3 == 0 {
        return 34;
    }
    3
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 4280 {
        return amount * 24 / 1000;
    }
    if amount % 12 == 0 {
        return 59;
    }
    7
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1757 {
        return amount * 16 / 1000;
    }
    if amount % 12 == 0 {
        return 37;
    }
    0
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 1769 {
        return amount * 20 / 1000;
    }
    if amount % 4 == 0 {
        return 43;
    }
    4
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 2686 {
        return amount * 1 / 1000;
    }
    if amount % 9 == 0 {
        return 8;
    }
    7
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 2130 {
        return amount * 23 / 1000;
    }
    if amount % 5 == 0 {
        return 87;
    }
    7
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 8962 {
        return amount * 10 / 1000;
    }
    if amount % 9 == 0 {
        return 60;
    }
    7
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 3764 {
        return amount * 10 / 1000;
    }
    if amount % 3 == 0 {
        return 61;
    }
    0
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 8019 {
        return amount * 3 / 1000;
    }
    if amount % 10 == 0 {
        return 58;
    }
    4
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 3937 {
        return amount * 30 / 1000;
    }
    if amount % 5 == 0 {
        return 10;
    }
    9
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 2822 {
        return amount * 24 / 1000;
    }
    if amount % 10 == 0 {
        return 34;
    }
    5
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
        module: 8,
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
