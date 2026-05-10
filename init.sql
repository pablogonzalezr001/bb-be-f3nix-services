CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS current_credits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    balance DECIMAL(19, 2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS offered_credits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    interest_rate DECIMAL(5, 2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS credit_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    current_credit_id BIGINT NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    payment_date DATE NOT NULL,
    FOREIGN KEY (current_credit_id) REFERENCES current_credits(id)
);

-- Insert dummy data
INSERT INTO users (name, email) VALUES ('Juan Perez', 'juan.perez@example.com');
INSERT INTO users (name, email) VALUES ('Maria Lopez', 'maria.lopez@example.com');
INSERT INTO users (name, email) VALUES ('Carlos Ramirez', 'carlos.ramirez@example.com');

INSERT INTO current_credits (user_id, amount, balance) VALUES (1, 10000.00, 8000.00);
INSERT INTO current_credits (user_id, amount, balance) VALUES (2, 5000.00, 5000.00);
INSERT INTO current_credits (user_id, amount, balance) VALUES (3, 50000.00, 45000.00);

INSERT INTO offered_credits (user_id, amount, interest_rate) VALUES (1, 20000.00, 5.5);
INSERT INTO offered_credits (user_id, amount, interest_rate) VALUES (2, 10000.00, 6.0);
INSERT INTO offered_credits (user_id, amount, interest_rate) VALUES (3, 100000.00, 4.5);

INSERT INTO credit_payments (current_credit_id, amount, payment_date) VALUES (1, 1000.00, '2023-01-15');
INSERT INTO credit_payments (current_credit_id, amount, payment_date) VALUES (1, 1000.00, '2023-02-15');
INSERT INTO credit_payments (current_credit_id, amount, payment_date) VALUES (3, 5000.00, '2023-03-01');
