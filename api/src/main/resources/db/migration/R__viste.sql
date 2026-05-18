-- Le viste per il cruscotto del Comune, che legge il database di Scaffale.
-- È una migrazione ripetibile: Flyway ricrea le viste ogni volta che questo file cambia.
create or replace view prestiti_aperti as
select l.id, l.inventory_number, l.card_number, l.loaned_on, l.due_on, l.renewals
from loan l
where l.returned_on is null;
