CREATE TABLE IF NOT EXISTS wallet (
    id BIGINT NOT NULL AUTO_INCREMENT,
    balance DECIMAL(38,2),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS transaction_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    amount DECIMAL(38,2),
    wallet_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_transaction_wallet
        FOREIGN KEY (wallet_id) REFERENCES wallet(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS system_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    message VARCHAR(255),
    PRIMARY KEY (id)
);
