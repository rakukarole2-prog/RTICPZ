-- RTICPZ 018: allow an authenticated owner to delete only objects
-- stored under their own Auth UID folder in the two private RTICPZ buckets.
CREATE POLICY "RTICPZ authenticated users delete own media"
ON storage.objects
FOR DELETE
TO authenticated
USING (
  bucket_id IN ('rticpz-media', 'rticpz-private-media')
  AND (SELECT auth.uid())::text = (storage.foldername(name))[1]
);
