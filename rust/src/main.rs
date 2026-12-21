mod modules;

use axum::{Json, Router, extract::State, http::StatusCode, routing::get};
use futures::future::try_join_all;
use serde::{Deserialize, Serialize};
use std::collections::{BTreeMap, HashMap};

#[derive(Deserialize)]
struct Order {
    customer: String,
    category: String,
    status: String,
    amount_cents: i64,
}

#[derive(Deserialize)]
struct Page {
    orders: Vec<Order>,
}

#[derive(Serialize)]
struct Customer {
    customer: String,
    total_cents: i64,
}

#[derive(Serialize)]
struct Report {
    orders: usize,
    total_cents: i64,
    by_category: BTreeMap<String, i64>,
    by_status: BTreeMap<String, usize>,
    top_customers: Vec<Customer>,
    p95_amount_cents: i64,
}

#[derive(Clone)]
struct App {
    client: reqwest::Client,
    upstream: String,
}

fn analyze(pages: Vec<Page>) -> Report {
    let (mut total, mut amounts) = (0, Vec::new());
    let mut by_category = BTreeMap::new();
    let mut by_status = BTreeMap::new();
    let mut customers: HashMap<String, i64> = HashMap::new();
    for o in pages.into_iter().flat_map(|p| p.orders) {
        total += o.amount_cents;
        amounts.push(o.amount_cents);
        *by_category.entry(o.category).or_insert(0) += o.amount_cents;
        *by_status.entry(o.status).or_insert(0) += 1;
        *customers.entry(o.customer).or_insert(0) += o.amount_cents;
    }
    let mut top: Vec<Customer> = customers
        .into_iter()
        .map(|(customer, total_cents)| Customer { customer, total_cents })
        .collect();
    top.sort_by(|a, b| b.total_cents.cmp(&a.total_cents).then_with(|| a.customer.cmp(&b.customer)));
    top.truncate(5);
    amounts.sort_unstable();
    let n = amounts.len();
    Report {
        orders: n,
        total_cents: total,
        by_category,
        by_status,
        top_customers: top,
        p95_amount_cents: if n > 0 { amounts[(n * 95).div_ceil(100) - 1] } else { 0 },
    }
}

async fn report(State(app): State<App>) -> Result<Json<Report>, StatusCode> {
    let requests = (1..=10).map(|page| {
        let url = format!("{}/orders?page={page}", app.upstream);
        let client = app.client.clone();
        async move { client.get(url).send().await?.error_for_status()?.json::<Page>().await }
    });
    let pages = try_join_all(requests).await.map_err(|_| StatusCode::BAD_GATEWAY)?;
    Ok(Json(analyze(pages)))
}

#[tokio::main]
async fn main() {
    let app = App {
        client: reqwest::Client::new(),
        upstream: std::env::var("UPSTREAM_URL").unwrap_or_else(|_| "http://localhost:9000".into()),
    };
    let port = std::env::var("PORT").unwrap_or_else(|_| "8080".into());
    let router = Router::new()
        .route("/health", get(|| async { "ok" }))
        .route("/report", get(report))
        .with_state(app);
    let router = modules::routes(router);
    let listener = tokio::net::TcpListener::bind(format!("0.0.0.0:{port}")).await.unwrap();
    axum::serve(listener, router).await.unwrap();
}
