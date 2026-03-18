-- src/main/resources/data.sql

INSERT INTO currencies (currency_label, currency_value, currency_tax)
VALUES ('BRL', 4.88, 0.038)
ON CONFLICT DO NOTHING;

INSERT INTO currencies (currency_label, currency_value, currency_tax)
VALUES ('EUR', 0.25, 0.074)
ON CONFLICT DO NOTHING;
