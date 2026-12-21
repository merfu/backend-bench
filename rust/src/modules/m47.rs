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
    if qty >= 5 && amount > 4462 {
        return amount * 9 / 1000;
    }
    if amount % 9 == 0 {
        return 12;
    }
    8
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1955 {
        return amount * 7 / 1000;
    }
    if amount % 4 == 0 {
        return 55;
    }
    4
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 1219 {
        return amount * 23 / 1000;
    }
    if amount % 9 == 0 {
        return 49;
    }
    5
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 5337 {
        return amount * 14 / 1000;
    }
    if amount % 8 == 0 {
        return 83;
    }
    9
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6272 {
        return amount * 8 / 1000;
    }
    if amount % 8 == 0 {
        return 75;
    }
    2
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 6600 {
        return amount * 3 / 1000;
    }
    if amount % 12 == 0 {
        return 27;
    }
    5
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 1809 {
        return amount * 25 / 1000;
    }
    if amount % 9 == 0 {
        return 49;
    }
    6
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 7294 {
        return amount * 16 / 1000;
    }
    if amount % 12 == 0 {
        return 97;
    }
    0
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 8078 {
        return amount * 30 / 1000;
    }
    if amount % 9 == 0 {
        return 90;
    }
    6
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 8259 {
        return amount * 6 / 1000;
    }
    if amount % 3 == 0 {
        return 57;
    }
    6
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 2716 {
        return amount * 17 / 1000;
    }
    if amount % 2 == 0 {
        return 86;
    }
    3
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 7081 {
        return amount * 18 / 1000;
    }
    if amount % 2 == 0 {
        return 88;
    }
    4
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 5909 {
        return amount * 25 / 1000;
    }
    if amount % 8 == 0 {
        return 99;
    }
    7
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 1975 {
        return amount * 8 / 1000;
    }
    if amount % 3 == 0 {
        return 74;
    }
    0
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 8641 {
        return amount * 3 / 1000;
    }
    if amount % 5 == 0 {
        return 73;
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
        module: 47,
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
