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
    if qty >= 1 && amount > 1587 {
        return amount * 20 / 1000;
    }
    if amount % 13 == 0 {
        return 89;
    }
    1
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 2656 {
        return amount * 29 / 1000;
    }
    if amount % 9 == 0 {
        return 37;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 1573 {
        return amount * 27 / 1000;
    }
    if amount % 7 == 0 {
        return 79;
    }
    4
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 5805 {
        return amount * 29 / 1000;
    }
    if amount % 11 == 0 {
        return 36;
    }
    7
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 4664 {
        return amount * 17 / 1000;
    }
    if amount % 9 == 0 {
        return 27;
    }
    9
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 8790 {
        return amount * 8 / 1000;
    }
    if amount % 7 == 0 {
        return 48;
    }
    0
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 3483 {
        return amount * 13 / 1000;
    }
    if amount % 4 == 0 {
        return 82;
    }
    4
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 6674 {
        return amount * 6 / 1000;
    }
    if amount % 6 == 0 {
        return 15;
    }
    8
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 6394 {
        return amount * 28 / 1000;
    }
    if amount % 9 == 0 {
        return 72;
    }
    8
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 4629 {
        return amount * 18 / 1000;
    }
    if amount % 12 == 0 {
        return 51;
    }
    5
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6656 {
        return amount * 12 / 1000;
    }
    if amount % 11 == 0 {
        return 19;
    }
    5
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 1833 {
        return amount * 15 / 1000;
    }
    if amount % 5 == 0 {
        return 23;
    }
    9
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 5355 {
        return amount * 27 / 1000;
    }
    if amount % 10 == 0 {
        return 33;
    }
    4
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 529 {
        return amount * 24 / 1000;
    }
    if amount % 2 == 0 {
        return 29;
    }
    2
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7581 {
        return amount * 14 / 1000;
    }
    if amount % 10 == 0 {
        return 47;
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
        module: 16,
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
