-- Minimal PostgreSQL fixture for CI to syntax-check RTICPZ Supabase migrations.
-- This is NOT a production Supabase emulator and does not validate platform policy behavior.
CREATE ROLE anon NOLOGIN;
CREATE ROLE authenticated NOLOGIN;
CREATE SCHEMA auth;
CREATE TABLE auth.users (
 id UUID PRIMARY KEY,
 email TEXT UNIQUE,
 phone TEXT UNIQUE,
 email_confirmed_at TIMESTAMPTZ,
 phone_confirmed_at TIMESTAMPTZ
);
CREATE OR REPLACE FUNCTION auth.uid()
RETURNS UUID LANGUAGE sql STABLE AS $$
 SELECT NULLIF(current_setting('request.jwt.claim.sub',true),'')::uuid
$$;
CREATE SCHEMA storage;
CREATE TABLE storage.buckets (
 id TEXT PRIMARY KEY,
 name TEXT NOT NULL,
 public BOOLEAN NOT NULL DEFAULT false,
 file_size_limit BIGINT,
 allowed_mime_types TEXT[]
);
CREATE TABLE storage.objects (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
 bucket_id TEXT NOT NULL REFERENCES storage.buckets(id),
 name TEXT NOT NULL,
 owner_id UUID
);
CREATE OR REPLACE FUNCTION storage.foldername(name TEXT)
RETURNS TEXT[] LANGUAGE sql IMMUTABLE AS $$
 SELECT (string_to_array(name,'/'))[1:array_length(string_to_array(name,'/'),1)-1]
$$;

-- Legacy private bucket exists only to exercise the two-bucket hardening migration.
INSERT INTO storage.buckets (id,name,public,file_size_limit,allowed_mime_types)
VALUES ('rticpz-media','rticpz-media',false,104857600,
 ARRAY['video/mp4','image/jpeg','audio/mpeg'])
ON CONFLICT (id) DO NOTHING;
