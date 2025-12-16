CREATE TABLE IF NOT EXISTS announcements (
    id BIGSERIAL PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    publication_date TEXT NOT NULL,
    attachment_url TEXT,
    send_notification BOOLEAN DEFAULT false,
    is_scheduled BOOLEAN DEFAULT false,
    view_count INTEGER DEFAULT 0,
    attachment_count INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Create index for faster searches
CREATE INDEX IF NOT EXISTS idx_announcements_publication_date ON announcements(publication_date);
CREATE INDEX IF NOT EXISTS idx_announcements_title ON announcements(title);

-- Add RLS (Row Level Security) policies
ALTER TABLE announcements ENABLE ROW LEVEL SECURITY;

-- Policy: Allow authenticated users to read announcements
CREATE POLICY "Allow authenticated users to read announcements"
    ON announcements FOR SELECT
    TO authenticated
    USING (true);

-- Policy: Allow authenticated users to insert announcements
CREATE POLICY "Allow authenticated users to insert announcements"
    ON announcements FOR INSERT
    TO authenticated
    WITH CHECK (true);

-- Policy: Allow authenticated users to update announcements
CREATE POLICY "Allow authenticated users to update announcements"
    ON announcements FOR UPDATE
    TO authenticated
    USING (true);

-- Policy: Allow authenticated users to delete announcements
CREATE POLICY "Allow authenticated users to delete announcements"
    ON announcements FOR DELETE
    TO authenticated
    USING (true);





