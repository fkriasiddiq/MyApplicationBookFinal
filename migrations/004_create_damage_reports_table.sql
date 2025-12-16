CREATE TABLE IF NOT EXISTS damage_reports (
    id BIGSERIAL PRIMARY KEY,
    book_title TEXT NOT NULL,
    book_author TEXT NOT NULL,
    book_category TEXT NOT NULL,
    book_code TEXT NOT NULL,
    damage_category TEXT NOT NULL,
    damage_details TEXT NOT NULL,
    proof_image_url TEXT,
    admin_name TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Create index for faster searches
CREATE INDEX IF NOT EXISTS idx_damage_reports_book_code ON damage_reports(book_code);
CREATE INDEX IF NOT EXISTS idx_damage_reports_created_at ON damage_reports(created_at);

-- Add RLS (Row Level Security) policies
ALTER TABLE damage_reports ENABLE ROW LEVEL SECURITY;

-- Policy: Allow authenticated users to read damage reports
CREATE POLICY "Allow authenticated users to read damage reports"
    ON damage_reports FOR SELECT
    TO authenticated
    USING (true);

-- Policy: Allow authenticated users to insert damage reports
CREATE POLICY "Allow authenticated users to insert damage reports"
    ON damage_reports FOR INSERT
    TO authenticated
    WITH CHECK (true);

-- Policy: Allow authenticated users to update damage reports
CREATE POLICY "Allow authenticated users to update damage reports"
    ON damage_reports FOR UPDATE
    TO authenticated
    USING (true);

-- Policy: Allow authenticated users to delete damage reports
CREATE POLICY "Allow authenticated users to delete damage reports"
    ON damage_reports FOR DELETE
    TO authenticated
    USING (true);



