-- Seed data for Library Management System

-- Insert sample books
INSERT INTO books (title, author, isbn, published_year, availability_status, description, genre, deleted, created_at, updated_at) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', '978-0743273565', 1925, 'AVAILABLE', 'A novel set in the Jazz Age', 'Classic', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('To Kill a Mockingbird', 'Harper Lee', '978-0446310789', 1960, 'BORROWED', 'A novel about racial injustice', 'Classic', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('1984', 'George Orwell', '978-0451524935', 1949, 'AVAILABLE', 'Dystopian social science fiction', 'Science Fiction', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pride and Prejudice', 'Jane Austen', '978-1503290563', 1813, 'RESERVED', 'Romantic novel', 'Romance', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Catcher in the Rye', 'J.D. Salinger', '978-0316769488', 1951, 'BORROWED', 'Coming-of-age novel', 'Classic', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Harry Potter and the Philosopher''s Stone', 'J.K. Rowling', '978-0747532699', 1997, 'AVAILABLE', 'Fantasy novel', 'Fantasy', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Lord of the Rings', 'J.R.R. Tolkien', '978-0544003415', 1954, 'AVAILABLE', 'Epic high fantasy', 'Fantasy', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Da Vinci Code', 'Dan Brown', '978-0307474278', 2003, 'BORROWED', 'Mystery thriller', 'Thriller', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Alchemist', 'Paulo Coelho', '978-0062315007', 1988, 'AVAILABLE', 'Adventure fiction', 'Adventure', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Becoming', 'Michelle Obama', '978-1524763138', 2018, 'AVAILABLE', 'Autobiography', 'Biography', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample wishlists (for borrowed and reserved books)
INSERT INTO wishlists (book_id, user_id, user_email, notified, created_at) VALUES
(2, 101, 'user101@example.com', false, CURRENT_TIMESTAMP),
(2, 102, 'user102@example.com', false, CURRENT_TIMESTAMP),
(2, 103, 'user103@example.com', false, CURRENT_TIMESTAMP),
(4, 104, 'user104@example.com', false, CURRENT_TIMESTAMP),
(5, 105, 'user105@example.com', false, CURRENT_TIMESTAMP),
(5, 106, 'user106@example.com', false, CURRENT_TIMESTAMP),
(8, 107, 'user107@example.com', false, CURRENT_TIMESTAMP);
