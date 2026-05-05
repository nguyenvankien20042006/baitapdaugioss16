INSERT INTO wallet (balance)
SELECT * FROM (
    SELECT 100000.00
) AS tmp
WHERE NOT EXISTS (
    SELECT 1 FROM wallet WHERE id = 1
);

INSERT INTO wallet (balance)
SELECT * FROM (
    SELECT 50000.00
) AS tmp
WHERE NOT EXISTS (
    SELECT 1 FROM wallet WHERE id = 2
);

INSERT INTO transaction_history (amount, wallet_id)
SELECT * FROM (
    SELECT 20000.00, 1
) AS tmp
WHERE NOT EXISTS (
    SELECT 1 FROM transaction_history WHERE id = 1
);

INSERT INTO transaction_history (amount, wallet_id)
SELECT * FROM (
    SELECT 15000.00, 1
) AS tmp
WHERE NOT EXISTS (
    SELECT 1 FROM transaction_history WHERE id = 2
);

INSERT INTO transaction_history (amount, wallet_id)
SELECT * FROM (
    SELECT 10000.00, 2
) AS tmp
WHERE NOT EXISTS (
    SELECT 1 FROM transaction_history WHERE id = 3
);

INSERT INTO system_log (message)
SELECT * FROM (
    SELECT 'Khoi tao du lieu mau'
) AS tmp
WHERE NOT EXISTS (
    SELECT 1 FROM system_log WHERE id = 1
);
