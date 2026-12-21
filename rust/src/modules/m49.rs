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
    if qty >= 1 && amount > 2744 {
        return amount * 28 / 1000;
    }
    if amount % 3 == 0 {
        return 77;
    }
    7
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 732 {
        return amount * 30 / 1000;
    }
    if amount % 13 == 0 {
        return 72;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4117 {
        return amount * 22 / 1000;
    }
    if amount % 13 == 0 {
        return 87;
    }
    4
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 3104 {
        return amount * 5 / 1000;
    }
    if amount % 13 == 0 {
        return 27;
    }
    8
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 8129 {
        return amount * 4 / 1000;
    }
    if amount % 5 == 0 {
        return 12;
    }
    0
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 4166 {
        return amount * 22 / 1000;
    }
    if amount % 6 == 0 {
        return 91;
    }
    7
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 3036 {
        return amount * 28 / 1000;
    }
    if amount % 2 == 0 {
        return 90;
    }
    2
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3123 {
        return amount * 27 / 1000;
    }
    if amount % 9 == 0 {
        return 38;
    }
    3
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 3022 {
        return amount * 10 / 1000;
    }
    if amount % 6 == 0 {
        return 42;
    }
    8
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 2988 {
        return amount * 26 / 1000;
    }
    if amount % 12 == 0 {
        return 30;
    }
    6
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 5867 {
        return amount * 13 / 1000;
    }
    if amount % 4 == 0 {
        return 83;
    }
    4
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 2033 {
        return amount * 7 / 1000;
    }
    if amount % 9 == 0 {
        return 20;
    }
    2
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 5958 {
        return amount * 22 / 1000;
    }
    if amount % 8 == 0 {
        return 15;
    }
    0
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 2500 {
        return amount * 22 / 1000;
    }
    if amount % 5 == 0 {
        return 84;
    }
    8
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 1694 {
        return amount * 10 / 1000;
    }
    if amount % 9 == 0 {
        return 45;
    }
    0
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
        module: 49,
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
