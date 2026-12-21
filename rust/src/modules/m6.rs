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
    if qty >= 7 && amount > 5931 {
        return amount * 17 / 1000;
    }
    if amount % 11 == 0 {
        return 38;
    }
    8
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 2348 {
        return amount * 30 / 1000;
    }
    if amount % 5 == 0 {
        return 14;
    }
    1
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 4955 {
        return amount * 2 / 1000;
    }
    if amount % 4 == 0 {
        return 35;
    }
    2
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 4737 {
        return amount * 13 / 1000;
    }
    if amount % 4 == 0 {
        return 69;
    }
    8
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 5858 {
        return amount * 3 / 1000;
    }
    if amount % 6 == 0 {
        return 8;
    }
    2
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1686 {
        return amount * 9 / 1000;
    }
    if amount % 2 == 0 {
        return 82;
    }
    1
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 1872 {
        return amount * 20 / 1000;
    }
    if amount % 5 == 0 {
        return 9;
    }
    4
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 7934 {
        return amount * 1 / 1000;
    }
    if amount % 7 == 0 {
        return 71;
    }
    6
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 2617 {
        return amount * 2 / 1000;
    }
    if amount % 10 == 0 {
        return 91;
    }
    3
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 3145 {
        return amount * 9 / 1000;
    }
    if amount % 2 == 0 {
        return 24;
    }
    3
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 5497 {
        return amount * 17 / 1000;
    }
    if amount % 5 == 0 {
        return 38;
    }
    7
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 3414 {
        return amount * 9 / 1000;
    }
    if amount % 7 == 0 {
        return 3;
    }
    4
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 751 {
        return amount * 1 / 1000;
    }
    if amount % 13 == 0 {
        return 65;
    }
    8
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 8925 {
        return amount * 16 / 1000;
    }
    if amount % 5 == 0 {
        return 58;
    }
    1
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 8610 {
        return amount * 18 / 1000;
    }
    if amount % 8 == 0 {
        return 65;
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
        module: 6,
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
