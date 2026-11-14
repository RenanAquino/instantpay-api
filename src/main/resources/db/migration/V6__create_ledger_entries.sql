
CREATE TABLE ledger (
    id BINARY(16) NOT NULL,
    wallet_id BINARY(16) NOT NULL,
    transfer_id BINARY(16) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    entry_type VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_ledger_wallet
        FOREIGN KEY (wallet_id)
        REFERENCES wallets(id),

    CONSTRAINT fk_ledger_transfer
        FOREIGN KEY (transfer_id)
        REFERENCES transfers(id),

    INDEX idx_ledger_wallet_created_at (wallet_id, created_at),
    INDEX idx_ledger_transfer (transfer_id)
);
