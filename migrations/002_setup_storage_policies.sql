DROP POLICY IF EXISTS "Allow authenticated users to upload to book bucket" ON storage.objects;
DROP POLICY IF EXISTS "Allow authenticated users to read from book bucket" ON storage.objects;
DROP POLICY IF EXISTS "Allow authenticated users to update in book bucket" ON storage.objects;
DROP POLICY IF EXISTS "Allow authenticated users to delete from book bucket" ON storage.objects;
DROP POLICY IF EXISTS "Allow public to read from book bucket" ON storage.objects;

-- Policy: Allow authenticated users to upload to book bucket
CREATE POLICY "Allow authenticated users to upload to book bucket"
ON storage.objects FOR INSERT
TO authenticated
WITH CHECK (bucket_id = 'book');

-- Policy: Allow authenticated users to read files
CREATE POLICY "Allow authenticated users to read from book bucket"
ON storage.objects FOR SELECT
TO authenticated
USING (bucket_id = 'book');

-- Policy: Allow public to read files (important for public URLs)
CREATE POLICY "Allow public to read from book bucket"
ON storage.objects FOR SELECT
TO public
USING (bucket_id = 'book');

-- Policy: Allow authenticated users to update files
CREATE POLICY "Allow authenticated users to update in book bucket"
ON storage.objects FOR UPDATE
TO authenticated
USING (bucket_id = 'book')
WITH CHECK (bucket_id = 'book');

-- Policy: Allow authenticated users to delete files
CREATE POLICY "Allow authenticated users to delete from book bucket"
ON storage.objects FOR DELETE
TO authenticated
USING (bucket_id = 'book');





