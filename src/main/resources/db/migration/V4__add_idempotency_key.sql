alter table money_transaction add column idempotency_key varchar(64);

create unique index uq_txn_idempotency
    on money_transaction (initiated_by, idempotency_key)
    where idempotency_key is not NULL;