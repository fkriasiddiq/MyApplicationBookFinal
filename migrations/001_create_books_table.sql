CREATE TABLE IF NOT EXISTS books (
    id BIGSERIAL PRIMARY KEY,
    cover_url TEXT,
    title TEXT NOT NULL,
    author TEXT NOT NULL,
    category TEXT NOT NULL,
    book_code TEXT NOT NULL,
    series TEXT,
    language TEXT NOT NULL,
    publisher TEXT NOT NULL,
    city_of_publication TEXT NOT NULL,
    year_of_publication TEXT NOT NULL,
    entry_date TEXT NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Create index for faster searches
CREATE INDEX IF NOT EXISTS idx_books_title ON books(title);
CREATE INDEX IF NOT EXISTS idx_books_category ON books(category);
CREATE INDEX IF NOT EXISTS idx_books_book_code ON books(book_code);

-- Add RLS (Row Level Security) policies if needed
ALTER TABLE books ENABLE ROW LEVEL SECURITY;

-- Policy: Allow authenticated users to read books
CREATE POLICY "Allow authenticated users to read books"
    ON books FOR SELECT
    TO authenticated
    USING (true);

-- Policy: Allow authenticated users to insert books
CREATE POLICY "Allow authenticated users to insert books"
    ON books FOR INSERT
    TO authenticated
    WITH CHECK (true);

-- Policy: Allow authenticated users to update books
CREATE POLICY "Allow authenticated users to update books"
    ON books FOR UPDATE
    TO authenticated
    USING (true);

-- Policy: Allow authenticated users to delete books
CREATE POLICY "Allow authenticated users to delete books"
    ON books FOR DELETE
    TO authenticated
    USING (true);





