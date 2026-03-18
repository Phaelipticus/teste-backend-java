INSERT INTO books (book_name, book_price) VALUES ('Java Fundamentals', 49.90)
ON CONFLICT DO NOTHING;

INSERT INTO books (book_name, book_price) VALUES ('Node - The comprehensive guide', 35.64)
ON CONFLICT DO NOTHING;

INSERT INTO books (book_name, book_price) VALUES ('Java For Masters', 97.48)
ON CONFLICT DO NOTHING;
