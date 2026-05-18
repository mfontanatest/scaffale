-- Quante volte è stato rinnovato un prestito (al massimo una).
alter table loan add column renewals integer not null default 0;
