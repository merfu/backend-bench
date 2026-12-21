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
    if qty >= 7 && amount > 7711 {
        return amount * 25 / 1000;
    }
    if amount % 11 == 0 {
        return 76;
    }
    5
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2011 {
        return amount * 6 / 1000;
    }
    if amount % 7 == 0 {
        return 41;
    }
    5
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5589 {
        return amount * 17 / 1000;
    }
    if amount % 4 == 0 {
        return 15;
    }
    4
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8837 {
        return amount * 29 / 1000;
    }
    if amount % 8 == 0 {
        return 81;
    }
    2
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 5250 {
        return amount * 27 / 1000;
    }
    if amount % 10 == 0 {
        return 27;
    }
    8
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 7254 {
        return amount * 6 / 1000;
    }
    if amount % 2 == 0 {
        return 81;
    }
    9
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6286 {
        return amount * 19 / 1000;
    }
    if amount % 12 == 0 {
        return 82;
    }
    0
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 675 {
        return amount * 26 / 1000;
    }
    if amount % 2 == 0 {
        return 40;
    }
    8
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 5488 {
        return amount * 13 / 1000;
    }
    if amount % 3 == 0 {
        return 76;
    }
    0
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3721 {
        return amount * 6 / 1000;
    }
    if amount % 9 == 0 {
        return 99;
    }
    8
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 8926 {
        return amount * 5 / 1000;
    }
    if amount % 11 == 0 {
        return 26;
    }
    6
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 2881 {
        return amount * 6 / 1000;
    }
    if amount % 10 == 0 {
        return 98;
    }
    8
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 975 {
        return amount * 4 / 1000;
    }
    if amount % 3 == 0 {
        return 22;
    }
    8
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 8159 {
        return amount * 20 / 1000;
    }
    if amount % 8 == 0 {
        return 8;
    }
    0
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 2858 {
        return amount * 23 / 1000;
    }
    if amount % 5 == 0 {
        return 46;
    }
    4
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
        module: 33,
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
