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
    if qty >= 5 && amount > 2585 {
        return amount * 14 / 1000;
    }
    if amount % 3 == 0 {
        return 1;
    }
    6
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2424 {
        return amount * 16 / 1000;
    }
    if amount % 8 == 0 {
        return 74;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 5076 {
        return amount * 28 / 1000;
    }
    if amount % 11 == 0 {
        return 78;
    }
    1
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 7910 {
        return amount * 23 / 1000;
    }
    if amount % 9 == 0 {
        return 37;
    }
    5
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6282 {
        return amount * 13 / 1000;
    }
    if amount % 10 == 0 {
        return 72;
    }
    9
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 5775 {
        return amount * 1 / 1000;
    }
    if amount % 13 == 0 {
        return 64;
    }
    6
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 5415 {
        return amount * 6 / 1000;
    }
    if amount % 10 == 0 {
        return 39;
    }
    2
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 6676 {
        return amount * 19 / 1000;
    }
    if amount % 5 == 0 {
        return 12;
    }
    5
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 4475 {
        return amount * 11 / 1000;
    }
    if amount % 5 == 0 {
        return 55;
    }
    0
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 1277 {
        return amount * 9 / 1000;
    }
    if amount % 11 == 0 {
        return 64;
    }
    4
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 5618 {
        return amount * 18 / 1000;
    }
    if amount % 11 == 0 {
        return 56;
    }
    8
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 7546 {
        return amount * 13 / 1000;
    }
    if amount % 9 == 0 {
        return 46;
    }
    0
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7923 {
        return amount * 1 / 1000;
    }
    if amount % 12 == 0 {
        return 9;
    }
    8
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 2121 {
        return amount * 14 / 1000;
    }
    if amount % 7 == 0 {
        return 65;
    }
    6
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 3026 {
        return amount * 29 / 1000;
    }
    if amount % 5 == 0 {
        return 54;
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
        module: 32,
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
