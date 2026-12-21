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
    if qty >= 4 && amount > 4918 {
        return amount * 18 / 1000;
    }
    if amount % 4 == 0 {
        return 72;
    }
    7
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4435 {
        return amount * 6 / 1000;
    }
    if amount % 7 == 0 {
        return 46;
    }
    3
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 6675 {
        return amount * 21 / 1000;
    }
    if amount % 11 == 0 {
        return 27;
    }
    4
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 8771 {
        return amount * 7 / 1000;
    }
    if amount % 5 == 0 {
        return 58;
    }
    2
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7714 {
        return amount * 19 / 1000;
    }
    if amount % 7 == 0 {
        return 69;
    }
    3
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 8859 {
        return amount * 7 / 1000;
    }
    if amount % 4 == 0 {
        return 97;
    }
    1
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 1998 {
        return amount * 18 / 1000;
    }
    if amount % 6 == 0 {
        return 95;
    }
    6
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 2876 {
        return amount * 10 / 1000;
    }
    if amount % 2 == 0 {
        return 50;
    }
    1
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 4293 {
        return amount * 11 / 1000;
    }
    if amount % 5 == 0 {
        return 85;
    }
    1
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6422 {
        return amount * 26 / 1000;
    }
    if amount % 10 == 0 {
        return 98;
    }
    4
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 1579 {
        return amount * 23 / 1000;
    }
    if amount % 6 == 0 {
        return 12;
    }
    3
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 2566 {
        return amount * 27 / 1000;
    }
    if amount % 13 == 0 {
        return 52;
    }
    4
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7108 {
        return amount * 28 / 1000;
    }
    if amount % 9 == 0 {
        return 81;
    }
    2
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 3390 {
        return amount * 1 / 1000;
    }
    if amount % 7 == 0 {
        return 87;
    }
    5
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 913 {
        return amount * 22 / 1000;
    }
    if amount % 13 == 0 {
        return 90;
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
        module: 35,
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
