DELETE FROM orders;
DELETE FROM users;

INSERT INTO users (id, name) VALUES
    (1, '佐藤'),
    (2, '鈴木'),
    (3, '田中');

INSERT INTO orders (id, user_id, product_name, amount, ordered_on) VALUES
    (101, 1, 'エチオピア コーヒー', 1200, '2026-04-01'),
    (102, 1, 'コーヒー ドリッパー', 2000, '2026-05-10'),
    (103, 2, 'ダージリン ティー',   1500, '2026-05-11');
