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
    if qty >= 6 && amount > 2839 {
        return amount * 11 / 1000;
    }
    if amount % 5 == 0 {
        return 95;
    }
    0
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 7895 {
        return amount * 18 / 1000;
    }
    if amount % 4 == 0 {
        return 57;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7352 {
        return amount * 14 / 1000;
    }
    if amount % 5 == 0 {
        return 20;
    }
    0
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 5358 {
        return amount * 11 / 1000;
    }
    if amount % 4 == 0 {
        return 34;
    }
    7
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5711 {
        return amount * 15 / 1000;
    }
    if amount % 9 == 0 {
        return 15;
    }
    2
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 1431 {
        return amount * 21 / 1000;
    }
    if amount % 12 == 0 {
        return 28;
    }
    8
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 5189 {
        return amount * 4 / 1000;
    }
    if amount % 6 == 0 {
        return 97;
    }
    3
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7578 {
        return amount * 9 / 1000;
    }
    if amount % 5 == 0 {
        return 31;
    }
    1
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 5241 {
        return amount * 14 / 1000;
    }
    if amount % 4 == 0 {
        return 8;
    }
    4
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 762 {
        return amount * 15 / 1000;
    }
    if amount % 10 == 0 {
        return 44;
    }
    8
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 7758 {
        return amount * 1 / 1000;
    }
    if amount % 10 == 0 {
        return 37;
    }
    2
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7631 {
        return amount * 2 / 1000;
    }
    if amount % 8 == 0 {
        return 28;
    }
    4
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 2762 {
        return amount * 27 / 1000;
    }
    if amount % 4 == 0 {
        return 67;
    }
    3
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 3722 {
        return amount * 20 / 1000;
    }
    if amount % 3 == 0 {
        return 12;
    }
    9
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4987 {
        return amount * 6 / 1000;
    }
    if amount % 5 == 0 {
        return 18;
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
        module: 28,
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
