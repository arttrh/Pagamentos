CREATE TABLE payments
(
    payment_id BINARY(16) NOT NULL,
    business_reference VARCHAR(100) NOT NULL,
    source_system VARCHAR(100) NOT NULL,
    service_name VARCHAR(100) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    gateway VARCHAR(20) NOT NULL,
    method VARCHAR(20) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    external_payment_id VARCHAR(255),
    qr_code TEXT,
    pix_code TEXT,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_payments PRIMARY KEY (payment_id)
);