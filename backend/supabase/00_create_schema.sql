-- Run once in Supabase Dashboard > SQL Editor before the first backend deploy.
-- Keeping application tables outside public prevents accidental exposure through
-- Supabase's automatically generated Data API.
create schema if not exists app;

