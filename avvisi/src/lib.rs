//! avvisi: prepara i promemoria dei prestiti che scadono domani, con i dati di api.
//! Per ora risponde solo su /health.

use std::sync::Arc;

use axum::{Router, routing::get};

/// Lo stato del servizio: dove trovare api.
pub struct AppState {
    pub api_url: String,
    pub client: reqwest::Client,
}

async fn health() -> &'static str {
    "ok"
}

pub fn app(state: AppState) -> Router {
    Router::new()
        .route("/health", get(health))
        .with_state(Arc::new(state))
}
