-- A entidade ja declarava estes campos como unique, mas o banco nao tinha as
-- restricoes: sem elas dava para gravar dois pagamentos com a mesma referencia.
ALTER TABLE payments
    ADD CONSTRAINT uk_payments_business_reference UNIQUE (business_reference);

ALTER TABLE payments
    ADD CONSTRAINT uk_payments_external_payment_id UNIQUE (external_payment_id);
