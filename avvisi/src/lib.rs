//! avvisi: chiede ad api i prestiti che scadono domani e prepara i promemoria da inviare.
//! Non invia niente: restituisce i promemoria, che il server di posta del Comune manda la sera.

use std::collections::HashMap;
use std::fs::OpenOptions;
use std::io::Write;
use std::path::PathBuf;
use std::sync::Arc;

use axum::{Json, Router, extract::State, http::StatusCode, response::IntoResponse, routing::get};
use chrono::{Datelike, Local, NaiveDate};
use serde::{Deserialize, Serialize};

/// Domani.
pub fn tomorrow() -> NaiveDate {
    let today = Local::now().date_naive();
    NaiveDate::from_ymd_opt(today.year(), today.month(), today.day() + 1).unwrap()
}

/// Un prestito come lo restituisce `GET /api/reminders` di api (il record Loan di Scaffale).
#[derive(Debug, Clone, Deserialize, Serialize, PartialEq)]
#[serde(rename_all = "camelCase")]
pub struct Loan {
    pub id: i64,
    pub inventory_number: String,
    pub card_number: String,
    pub due_on: NaiveDate,
}

/// Un iscritto come lo restituisce `GET /api/members/{cardNumber}` di api.
#[derive(Debug, Clone, Deserialize, Serialize, PartialEq)]
#[serde(rename_all = "camelCase")]
pub struct Member {
    pub card_number: String,
    pub first_name: String,
    pub last_name: String,
    pub email: Option<String>,
}

/// Un promemoria da inviare.
#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
#[serde(rename_all = "camelCase")]
pub struct Reminder {
    pub loan_id: i64,
    pub card_number: String,
    pub to: Option<String>,
    pub due_on: NaiveDate,
    pub text: String,
}

/// La risposta di `GET /reminders`.
#[derive(Debug, Serialize, Deserialize, PartialEq)]
pub struct Reminders {
    pub date: NaiveDate,
    pub reminders: Vec<Reminder>,
}

/// Il promemoria di un prestito.
pub fn reminder(loan: &Loan, member: &Member) -> Reminder {
    Reminder {
        loan_id: loan.id,
        card_number: loan.card_number.clone(),
        to: member.email.clone(),
        due_on: loan.due_on,
        text: format!(
            "Gentile {} {}, il prestito della copia {} scade domani, {}.",
            member.first_name,
            member.last_name,
            loan.inventory_number,
            loan.due_on.format("%d/%m/%Y")
        ),
    }
}

// I promemoria già preparati, uno per riga: se la sera il server di posta chiama due volte, non
// arrivano due promemoria uguali. (Luca)
fn sent_file() -> PathBuf {
    std::env::temp_dir().join("avvisi-inviati.txt")
}

fn already_sent(loan: &Loan) -> bool {
    let key = format!("{} {}", loan.id, loan.due_on);
    std::fs::read_to_string(sent_file()).unwrap_or_default().lines().any(|line| line == key)
}

fn mark_sent(loan: &Loan) {
    let mut file = OpenOptions::new().create(true).append(true).open(sent_file()).unwrap();
    file.write_all(format!("{} {}\n", loan.id, loan.due_on).as_bytes()).unwrap();
}

fn count_sent() -> usize {
    std::fs::read_to_string(sent_file()).unwrap_or_default().lines().count()
}

#[derive(Debug, thiserror::Error)]
pub enum Error {
    #[error("api non risponde: {0}")]
    Api(#[from] reqwest::Error),
}

impl IntoResponse for Error {
    fn into_response(self) -> axum::response::Response {
        (StatusCode::BAD_GATEWAY, Json(serde_json::json!({ "error": self.to_string() }))).into_response()
    }
}

/// Lo stato del servizio: dove trovare api.
pub struct AppState {
    pub api_url: String,
    pub client: reqwest::Client,
}

async fn reminders(State(state): State<Arc<AppState>>) -> Result<Json<Reminders>, Error> {
    let date = tomorrow();
    let loans: Vec<Loan> = state
        .client
        .get(format!("{}/api/reminders", state.api_url))
        .send()
        .await?
        .error_for_status()?
        .json()
        .await?;
    let mut result = Vec::new();
    for loan in loans.iter().filter(|loan| loan.due_on == date) {
        if already_sent(loan) {
            continue;
        }
        let member: Member = state
            .client
            .get(format!("{}/api/members/{}", state.api_url, loan.card_number))
            .send()
            .await?
            .error_for_status()?
            .json()
            .await?;
        result.push(reminder(loan, &member));
        mark_sent(loan);
    }
    Ok(Json(Reminders { date, reminders: result }))
}

async fn health() -> &'static str {
    "ok"
}

pub fn app(state: AppState) -> Router {
    Router::new()
        .route("/reminders", get(reminders))
        .route("/health", get(health))
        .with_state(Arc::new(state))
}
