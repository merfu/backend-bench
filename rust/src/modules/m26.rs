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
    if qty >= 5 && amount > 2804 {
        return amount * 26 / 1000;
    }
    if amount % 11 == 0 {
        return 19;
    }
    4
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 8691 {
        return amount * 12 / 1000;
    }
    if amount % 10 == 0 {
        return 11;
    }
    8
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 8442 {
        return amount * 26 / 1000;
    }
    if amount % 8 == 0 {
        return 26;
    }
    3
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 1443 {
        return amount * 22 / 1000;
    }
    if amount % 8 == 0 {
        return 60;
    }
    3
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 653 {
        return amount * 26 / 1000;
    }
    if amount % 8 == 0 {
        return 59;
    }
    8
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6318 {
        return amount * 25 / 1000;
    }
    if amount % 3 == 0 {
        return 30;
    }
    6
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 4752 {
        return amount * 29 / 1000;
    }
    if amount % 10 == 0 {
        return 42;
    }
    7
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 3807 {
        return amount * 7 / 1000;
    }
    if amount % 5 == 0 {
        return 25;
    }
    1
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 5248 {
        return amount * 12 / 1000;
    }
    if amount % 11 == 0 {
        return 73;
    }
    5
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 8974 {
        return amount * 28 / 1000;
    }
    if amount % 4 == 0 {
        return 32;
    }
    0
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 6628 {
        return amount * 28 / 1000;
    }
    if amount % 3 == 0 {
        return 48;
    }
    7
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 3058 {
        return amount * 11 / 1000;
    }
    if amount % 11 == 0 {
        return 4;
    }
    5
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 837 {
        return amount * 4 / 1000;
    }
    if amount % 2 == 0 {
        return 27;
    }
    9
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 3999 {
        return amount * 9 / 1000;
    }
    if amount % 6 == 0 {
        return 55;
    }
    1
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 2644 {
        return amount * 9 / 1000;
    }
    if amount % 2 == 0 {
        return 44;
    }
    3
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
        module: 26,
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
