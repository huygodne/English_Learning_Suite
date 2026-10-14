import { readFileSync, writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const source = fileURLToPath(new URL('../02_database_data.sql', import.meta.url));
const destination = fileURLToPath(new URL('../supabase/01_seed_data.sql', import.meta.url));

let sql = readFileSync(source, 'utf8');

sql = sql
  .replace(/^USE\s+`?englishwebsite`?;\s*$/m, 'SET search_path TO app;')
  .replace(/^\s*SET\s+FOREIGN_KEY_CHECKS\s*=\s*[01];\s*$/gm, '')
  .replace(/TRUNCATE TABLE\s+([a-z_]+)\s*;/gi, 'TRUNCATE TABLE $1 RESTART IDENTITY CASCADE;')
  .replace('"admin@gmail.com"', "'admin@gmail.com'")
  .replace('"testuser@gmail.com"', "'testuser@gmail.com'")
  .replace(
    /INSERT IGNORE INTO tests[\s\S]*?;/g,
    (statement) => statement
      .replace('INSERT IGNORE INTO', 'INSERT INTO')
      .replace(/;\s*$/, '\nON CONFLICT (id) DO NOTHING;'),
  )
  .replace(
    /INSERT INTO answer_options[\s\S]*?;/g,
    (statement) => statement
      .replace(/,\s*1\)/g, ', TRUE)')
      .replace(/,\s*0\)/g, ', FALSE)'),
  )
  .replace(
    "(1, 'English Class A1', 'ABC123', 3, NOW(),",
    "(1, 'English Class A1', 'ABC123', 1, NOW(),",
  );

sql += `

-- Explicit IDs above do not advance PostgreSQL identity sequences.
SELECT setval(pg_get_serial_sequence('app.accounts', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM accounts;
SELECT setval(pg_get_serial_sequence('app.lessons', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM lessons;
SELECT setval(pg_get_serial_sequence('app.conversations', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM conversations;
SELECT setval(pg_get_serial_sequence('app.tests', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM tests;
SELECT setval(pg_get_serial_sequence('app.questions', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM questions;
SELECT setval(pg_get_serial_sequence('app.classes', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM classes;
`;

writeFileSync(destination, sql, 'utf8');

