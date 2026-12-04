ALTER TABLE wallets
ADD CONSTRAINT chk_wallet_balance_non_negative
CHECK (balance >= 0);

ALTER TABLE transfers
ADD CONSTRAINT chk_transfer_amount_positive
CHECK (amount > 0);

ALTER TABLE ledger
ADD CONSTRAINT chk_ledger_amount_positive
CHECK (amount > 0);


ALTER TABLE ledger
ADD CONSTRAINT uk_ledger_transfer_entry_type
UNIQUE (transfer_id, entry_type);