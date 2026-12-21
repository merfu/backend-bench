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
    if qty >= 3 && amount > 1038 {
        return amount * 9 / 1000;
    }
    if amount % 12 == 0 {
        return 13;
    }
    9
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6216 {
        return amount * 7 / 1000;
    }
    if amount % 9 == 0 {
        return 80;
    }
    6
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 1395 {
        return amount * 8 / 1000;
    }
    if amount % 8 == 0 {
        return 75;
    }
    0
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1394 {
        return amount * 20 / 1000;
    }
    if amount % 5 == 0 {
        return 32;
    }
    3
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3111 {
        return amount * 30 / 1000;
    }
    if amount % 11 == 0 {
        return 23;
    }
    5
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 7961 {
        return amount * 10 / 1000;
    }
    if amount % 8 == 0 {
        return 78;
    }
    4
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1606 {
        return amount * 8 / 1000;
    }
    if amount % 12 == 0 {
        return 50;
    }
    9
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 7274 {
        return amount * 10 / 1000;
    }
    if amount % 8 == 0 {
        return 92;
    }
    7
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 4487 {
        return amount * 3 / 1000;
    }
    if amount % 4 == 0 {
        return 22;
    }
    5
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 3556 {
        return amount * 1 / 1000;
    }
    if amount % 6 == 0 {
        return 51;
    }
    8
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 2382 {
        return amount * 11 / 1000;
    }
    if amount % 10 == 0 {
        return 50;
    }
    5
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1572 {
        return amount * 4 / 1000;
    }
    if amount % 8 == 0 {
        return 45;
    }
    8
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 6846 {
        return amount * 7 / 1000;
    }
    if amount % 9 == 0 {
        return 37;
    }
    5
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 7636 {
        return amount * 2 / 1000;
    }
    if amount % 6 == 0 {
        return 86;
    }
    0
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 3054 {
        return amount * 8 / 1000;
    }
    if amount % 13 == 0 {
        return 17;
    }
    1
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
        module: 34,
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
